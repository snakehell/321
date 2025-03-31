package com.icicall.lukoil.superproject.application.shipments;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActPositionMapper;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActs;
import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.shipments.EmptyTankerShipmentCreationEvent;
import com.icicall.lukoil.superproject.common.shipments.ShipmentDeletionEvent;
import com.icicall.lukoil.superproject.common.shipments.TransshipmentActData;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.enums.TransportationType;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.shipments.ShipmentIntegrationRequestStatus;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.RIVER;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.EMPTY_TANKER_SHIPMENT_CREATION;
import static com.icicall.lukoil.superproject.common.NotifyTypeConstants.SHIPMENT_DELETED;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.util.stream.Collectors.toList;

@Slf4j
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentService {
    Shipments shipments;
    TransshipmentActs transshipmentActs;
    ShipmentMapper mapper;
    TransshipmentActPositionMapper transshipmentActPositionMapper;
    ApplicationEventPublisher eventPublisher;
    ShipmentsDeletionDataQuery shipmentsDeletionDataQuery;
    IntegrationRequestService integrationRequestService;
    RequestedEntitiesFindQuery<Shipment> requestedEntitiesFindQuery;

    public Optional<Shipment> findByCode(String code) {
        return shipments.findByCode(code);
    }

    /**
     * Метод поиска отгрузок для создания/изменения актов перевалки в Загрузчике.
     * По умолчанию выбираются неудаленные и подтвержденные в случае разделенной отгрузки.
     * @param searchCriteria    Критерии поиска
     * @return                  Список отгрузок
     */
    public List<ShipmentDto> find(@NonNull ShipmentSearchCriteria searchCriteria) {
        return shipments.find(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public Collection<Shipment> getAllByTicketCode(String ticketCode) {
        return shipments.getAllByTicketCode(ticketCode);
    }

    public List<ShipmentDto> getAll(@NonNull ShipmentSearchCriteria searchCriteria) {
        return shipments.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public List<DocumentInfo> getDocumentInfo(@NonNull ShipmentSearchCriteria searchCriteria) {
        return shipments.getDocumentInfo(searchCriteria);
    }

    public ShipmentDto get(UUID id) {
        return mapper.mapToDto(shipments.get(id));
    }

    @Transactional
    public Shipment save(Shipment shipment) {
        boolean isNewShipment = findByCode(shipment.getCode()).isEmpty();
        Shipment saved = shipments.add(shipment);

        if (isNewShipment
                && Objects.equals(saved.getShipmentCondition().getCode(), RIVER)
                && saved.getTanker() == null) {

            eventPublisher.publishEvent(buildEmptyTankerShipmentCreationEvent(saved));
        }

        return saved;
    }

    @Transactional
    public RequestResult<Shipment> save(ShipmentDto shipmentDto) {
        UUID id = shipmentDto.getId();
        Shipment shipment = mapper.mapToEntity(shipmentDto);

        if (shipmentDto.getShipmentCondition().getTransportationType() == TransportationType.WATER
                && hasLinkedTransshipmentActPositions(id)) {

            if (!Objects.equals(shipment.getTanker(), shipments.get(id).getTanker())) {
                return RequestResult.buildFailureRequestResult(shipment,
                        "unableToSaveChangesThereAreRelatedDocuments");
            }
        }

        shipments.add(shipment);

        return RequestResult.buildSuccessRequestResult(shipment);
    }

    public boolean hasLinkedTransshipmentActPositions(@NonNull UUID shipmentId) {
        return shipments.hasLinkedTransshipmentActPositions(shipmentId);
    }

    @Transactional
    public void markDeletedByCode(@NonNull String code) {
        findByCode(code)
                .ifPresent(this::markDeleted);
    }

    @Transactional
    public void markDeletedByTicketCode(@NonNull String ticketCode) {
        getAllByTicketCode(ticketCode)
                .forEach(this::markDeleted);
    }

    @Transactional
    public void markDeleted(Shipment shipment) {
        shipment.setDeleted(true);
        Shipment saved = save(shipment);

        val acts = shipmentsDeletionDataQuery.perform(shipment.getId());
        if (CollectionUtils.isEmpty(acts)) {
            return;
        }

        eventPublisher.publishEvent(buildShipmentDeletedEvent(acts, saved));
    }

    private ShipmentDeletionEvent buildShipmentDeletedEvent(List<TransshipmentActData> acts,
                                                            Shipment shipment) {
        return ShipmentDeletionEvent.builder()
                .notifyType(SHIPMENT_DELETED)
                .number(shipment.getWaybillNumber())
                .date(shipment.getShipmentDate())
                .vehicleNumber(shipment.getVehicleNumber())
                .producerName(shipment.getRefinery().getName())
                .contract(shipment.getContractNumber())
                .ccd(shipment.getCcd())
                .shipmentCondition(shipment.getShipmentCondition().getName())
                .relatedDocuments(acts)
                .build();
    }

    private EmptyTankerShipmentCreationEvent buildEmptyTankerShipmentCreationEvent(Shipment shipment) {
        return EmptyTankerShipmentCreationEvent.builder()
                .notifyType(EMPTY_TANKER_SHIPMENT_CREATION)
                .id(shipment.getId())
                .number(shipment.getWaybillNumber())
                .date(shipment.getShipmentDate())
                .vehicleNumber(shipment.getVehicleNumber())
                .producerName(shipment.getRefinery().getName())
                .contract(shipment.getContractNumber())
                .ccd(shipment.getCcd())
                .productName(shipment.getMaterialTechnicalResource().getName())
                .destinationPointName(extractField(shipment.getDestinationStation(), RouteNode::getName))
                .cargoType(CargoType.OIL_PRODUCT)
                .departurePointId(extractField(shipment.getDepartureStation(), RouteNode::getId))
                .destinationPointId(extractField(shipment.getDestinationStation(), RouteNode::getId))
                .productId(shipment.getMaterialTechnicalResource().getId())
                .producerId(shipment.getRefinery().getId())
                .shipmentConditionId(shipment.getShipmentCondition().getId())
                .build();
    }

    public Set<ShipmentDto> checkIfShipmentsWereReceived(Set<UUID> actIds) {
        return shipments.checkIfShipmentsWereReceived(actIds);
    }

    public Collection<ShipmentDto> getDeletedShipments(@NonNull Collection<UUID> ids) {
        return shipments.getDeletedShipments(ids);
    }

    public Map<ShipmentDto, List<TransshipmentActPositionDto>> getNextActsPositions(Collection<UUID> shipmentIds,
                                                                                    boolean transshipmentFromShipment) {
        return transshipmentActs.getNextActsPositions(shipmentIds, transshipmentFromShipment)
                .stream()
                .map(transshipmentActPositionMapper::mapToDto)
                .collect(Collectors.groupingBy(TransshipmentActPositionDto::getShipment, toList()));
    }

    public boolean oppositeActPositionsExist(Collection<UUID> shipmentIds, boolean transshipmentFromShipment) {
        return transshipmentActs.oppositeActPositionsExist(shipmentIds, transshipmentFromShipment);
    }

    @Transactional
    public void exportTransportEventDates(@NotNull Collection<UUID> shipmentIds) {
        try {
            val entities = shipmentIds.stream()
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
            integrationRequestService.post(DataFlow.TRANSPORT_EVENT_DATES,
                    entities,
                    ShipmentIntegrationRequestStatus::new);
        } catch (Exception e) {
            log.error("Failed to post integration request of shipment transport events with ids = " + shipmentIds, e);
        }
    }

    public Collection<Shipment> getRequestedEntities(@NonNull UUID integrationRequestId) {
        return requestedEntitiesFindQuery.perform(integrationRequestId);
    }
}
