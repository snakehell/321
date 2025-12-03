package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.application.arrivalinfo.ArrivalInfoContent;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.shipments.Shipments;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.transportevents.TransportEventDatesRelation;
import com.icicall.lukoil.superproject.common.transportevents.TransportEventsInfo;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.utils.RequestStatus;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipments.ShipmentIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.utils.TransportEventDatesInfoContent;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.transportevents.TransportEventDatesRelation.SHIPMENT;
import static com.icicall.lukoil.superproject.common.transportevents.TransportEventDatesRelation.TRANSSHIPMENT_ACT;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Slf4j
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportEventDatesIntegrationService {
    TransshipmentActs transshipmentActs;
    Shipments shipments;
    IntegrationRequestService integrationRequestService;

    /**
     * Размещает запрос на интеграцию дат транспортных событий по акту с уведомлением.
     * @param ids                           идентификаторы актов
     * @param transportEventDatesRelation   принадлежность дат транспортных событий
     * @return                              статус обработки запроса
     */
    @Transactional
    public RequestStatus tryToExportTransportEventDates(
            @NotNull Collection<UUID> ids, @NonNull TransportEventDatesRelation transportEventDatesRelation) {
        return switch (transportEventDatesRelation) {
            case SHIPMENT -> exportShipmentsTransportEventDates(ids);
            case TRANSSHIPMENT_ACT -> exportTransshipmentActsTransportEventDates(ids);
        };
    }

    private RequestStatus exportTransshipmentActsTransportEventDates(@NotNull Collection<UUID> ids) {
        RequestStatus.RequestStatusBuilder requestStatusBuilder = RequestStatus.builder();
        try {
            Collection<TransshipmentActDto> invalidActs = transshipmentActs.getInvalidTransportEventDates(ids);
            Set<UUID> invalidActIds = invalidActs.stream()
                    .map(TransshipmentActDto::getId)
                    .collect(Collectors.toSet());

            Collection<UUID> validIds = new ArrayList<>(ids);
            validIds.removeAll(invalidActIds);

            exportTransportEventDates(validIds, TRANSSHIPMENT_ACT);

            invalidActs.forEach(act -> requestStatusBuilder.withMessage(
                    "transportEventDatesFieldsAreNotFilledInAct",
                    List.of(act.getNumber(), DateUtils.getDateFormatter().format(act.getDate()))));
        } catch (Exception e) {
            log.error("Failed to post integration request of shipment transport events with ids = " + ids, e);
        }
        return requestStatusBuilder.build();
    }

    private RequestStatus exportShipmentsTransportEventDates(@NotNull Collection<UUID> shipmentIds) {
        RequestStatus.RequestStatusBuilder requestStatusBuilder = RequestStatus.builder();
        try {
            Collection<ShipmentDto> invalidShipments = shipments.getInvalidTransportEventDates(shipmentIds);
            Set<UUID> invalidShipmentIds = invalidShipments.stream()
                    .map(ShipmentDto::getId)
                    .collect(Collectors.toSet());

            Collection<UUID> validIds = new ArrayList<>(shipmentIds);
            validIds.removeAll(invalidShipmentIds);

            exportTransportEventDates(validIds, SHIPMENT);

            invalidShipments.forEach(shipment -> requestStatusBuilder.withMessage(
                    "transportEventDatesFieldsAreNotFilledInShipment",
                    List.of(shipment.getWaybillNumber(),
                            DateUtils.getDateFormatter().format(shipment.getShipmentDate()))));
        } catch (Exception e) {
            log.error("Failed to post integration request of shipment transport events with ids = " + shipmentIds, e);
        }
        return requestStatusBuilder.build();
    }

    /**
     * Размещает запрос на интеграцию дат транспортных событий по акту.
     * @param ids                           идентификаторы актов
     * @param transportEventDatesRelation   принадлежность дат транспортных событий
     */
    @Transactional
    public void exportTransportEventDates(@NotNull Collection<UUID> ids,
                                          @NonNull TransportEventDatesRelation transportEventDatesRelation) {
        exportTransportEventDates(ids, transportEventDatesRelation, true, Duration.ZERO);
    }

    /**
     * Размещает запрос на интеграцию дат транспортных событий по акту.
     * @param ids                           идентификаторы актов
     * @param transportEventDatesRelation   принадлежность дат транспортных событий
     * @param onlyIntegrated                признак только ранее экспортированных актов
     * @param delay                         задержка публикации события
     */
    @Transactional
    public void exportTransportEventDates(@NotNull Collection<UUID> ids,
                                          @NonNull TransportEventDatesRelation transportEventDatesRelation,
                                          boolean onlyIntegrated,
                                          @NonNull Duration delay) {
        if (onlyIntegrated) {
            ids = findEverBeenIntegrated(ids, transportEventDatesRelation);
        }

        val entities = ids.stream()
                .map(entityId ->
                        new ExportEntity() {
                            @Override
                            public String getEntityId() {
                                return String.valueOf(entityId);
                            }

                            @Override
                            public Instant getEntityIntegrationVersion() {
                                return null;
                            }
                        })
                .toList();

        if (!CollectionUtils.isEmpty(entities)) {
            integrationRequestService.post(getDataFlow(transportEventDatesRelation),
                    entities,
                    getIntegrationRequestStatusSupplier(transportEventDatesRelation),
                    delay);
        }
    }

    private Collection<UUID> findEverBeenIntegrated(@NotNull Collection<UUID> ids,
                                                    @NonNull TransportEventDatesRelation transportEventDatesRelation) {
        if (transportEventDatesRelation == TRANSSHIPMENT_ACT) {
            return transshipmentActs.getEverBeenIntegrated(ids);
        }
        return ids;
    }

    @NonNull
    private DataFlow getDataFlow(TransportEventDatesRelation transportEventDatesRelation) {
        return switch (transportEventDatesRelation) {
            case SHIPMENT -> DataFlow.TRANSPORT_EVENT_DATES;
            case TRANSSHIPMENT_ACT -> DataFlow.ACT_TRANSPORT_EVENT_DATES;
            default -> throw new IllegalArgumentException("Unknown relation: " + transportEventDatesRelation);
        };
    }

    @NonNull
    private Supplier<IntegrationRequestStatus> getIntegrationRequestStatusSupplier(
            TransportEventDatesRelation transportEventDatesRelation) {
        return switch (transportEventDatesRelation) {
            case SHIPMENT -> ShipmentIntegrationRequestStatus::new;
            case TRANSSHIPMENT_ACT -> TransshipmentActIntegrationRequestStatus::new;
            default -> throw new IllegalArgumentException("Unknown relation: " + transportEventDatesRelation);
        };
    }

    /**
     * Проверяет наличие изменений транспортных событий для акта.
     * @param model     текущее состояние акта
     * @param compared  измененное состояние акта
     */
    public boolean isTransportEventDatesChanged(TransportEventDatesInfoContent model,
                                                TransportEventsInfo compared) {
        return !Objects.equals(get(model, TransportEventDatesInfoContent::getArrivalDate),
                        get(compared, TransportEventsInfo::getArrivalDate))
                || !Objects.equals(get(model, m -> extractField(m.getArrivalPoint(), RouteNode::getId)),
                        get(compared, c -> extractField(c.getArrivalPoint(), RouteNodeDto::getId)))
                || !Objects.equals(get(model, TransportEventDatesInfoContent::getBorderCrossingDate),
                        get(compared, TransportEventsInfo::getBorderCrossingDate))
                || !Objects.equals(get(model, m -> extractField(m.getBorderCrossingPoint(), RouteNode::getId)),
                        get(compared, c -> extractField(c.getBorderCrossingPoint(), RouteNodeDto::getId)))
                || !Objects.equals(get(model, TransportEventDatesInfoContent::getForwardingTerminationDate),
                        get(compared, TransportEventsInfo::getForwardingTerminationDate))
                || !Objects.equals(get(model, m -> extractField(m.getForwardingTerminationPoint(), RouteNode::getId)),
                        get(compared, c -> extractField(c.getForwardingTerminationPoint(), RouteNodeDto::getId)));
    }

    /**
     * Проверяет наличие изменений транспортных событий для акта.
     * @param model     текущее состояние акта
     * @param compared  измененное состояние акта
     */
    public boolean isTransportEventDatesChanged(TransportEventsInfo model,
                                                TransportEventsInfo compared) {
        return !Objects.equals(get(model, TransportEventsInfo::getArrivalDate),
                        get(compared, TransportEventsInfo::getArrivalDate))
                || !Objects.equals(get(model, m -> extractField(m.getArrivalPoint(), RouteNodeDto::getId)),
                        get(compared, c -> extractField(c.getArrivalPoint(), RouteNodeDto::getId)))
                || !Objects.equals(get(model, TransportEventsInfo::getBorderCrossingDate),
                        get(compared, TransportEventsInfo::getBorderCrossingDate))
                || !Objects.equals(get(model, m -> extractField(m.getBorderCrossingPoint(), RouteNodeDto::getId)),
                        get(compared, c -> extractField(c.getBorderCrossingPoint(), RouteNodeDto::getId)))
                || !Objects.equals(get(model, TransportEventsInfo::getForwardingTerminationDate),
                        get(compared, TransportEventsInfo::getForwardingTerminationDate))
                || !Objects.equals(get(model,
                                m -> extractField(m.getForwardingTerminationPoint(), RouteNodeDto::getId)),
                        get(compared, c -> extractField(c.getForwardingTerminationPoint(), RouteNodeDto::getId)));
    }

    /**
     * Проверяет корректность заполнения транспортных событий для акта.
     * @param transportEventsInfo   данные акта
     */
    public boolean isValidTransportEventDates(@NonNull TransportEventsInfo transportEventsInfo) {
        return transportEventsInfo.getArrivalDate() != null
                && transportEventsInfo.getArrivalPoint() != null
                && isTransportEventValid(transportEventsInfo.getForwardingTerminationDate(),
                        transportEventsInfo.getForwardingTerminationPoint())
                && isTransportEventValid(transportEventsInfo.getBorderCrossingDate(),
                        transportEventsInfo.getBorderCrossingPoint());
    }

    /**
     * Проверяет корректность заполнения транспортных событий для акта.
     * @param arrivalInfoContent    данные акта
     */
    public boolean isValidTransportEventDates(@NonNull ArrivalInfoContent arrivalInfoContent) {
        return arrivalInfoContent.getArrivalDate() != null
                && arrivalInfoContent.getArrivalPoint() != null
                && isTransportEventValid(arrivalInfoContent.getForwardingTerminationDate(),
                        arrivalInfoContent.getForwardingTerminationPoint())
                && isTransportEventValid(arrivalInfoContent.getBorderCrossingDate(),
                        arrivalInfoContent.getBorderCrossingPoint());
    }

    private <D, R> boolean isTransportEventValid(D date, R routeNode) {
        return date == null || routeNode != null;
    }

    private <T, E> T get(E entity, Function<E, T> extractor) {
        if (entity == null) {
            return null;
        }
        return extractor.apply(entity);
    }
}
