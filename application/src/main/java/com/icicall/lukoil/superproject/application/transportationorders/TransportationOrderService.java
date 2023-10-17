package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchMapper;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestHistoryQuery;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.requests.IntegrationResponseProcessableCheckQuery;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.application.transportationorders.transportationorderplacements.TransportationOrderPlacementConfig;
import com.icicall.lukoil.superproject.application.uploads.SaveUploadedFileEvent;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestResponse;
import com.icicall.lukoil.superproject.domain.main.transportationorders.ServicePayment;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrderIntegrationRequestStatus;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.YY;
import static com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType.MULTIPLE;
import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderService {
    RequestedEntitiesFindQuery<TransportationOrder> requestedEntitiesFindQuery;
    IntegrationResponseProcessableCheckQuery<TransportationOrder> integrationResponseProcessableCheckQuery;
    IntegrationRequestHistoryQuery<TransportationOrder> integrationRequestHistoryQuery;
    TransportationOrders transportationOrders;
    TransportationOrderMapper transportationOrderMapper;
    PlanBatchService planBatchService;
    PlanBatchMapper planBatchMapper;
    ApplicationEventPublisher publisher;
    IntegrationRequestService integrationRequestService;

    public Collection<TransportationOrder> getRequestedEntities(@NonNull UUID integrationRequestId) {
        return requestedEntitiesFindQuery.perform(integrationRequestId);
    }

    public List<TransportationOrderDto> getAll(@NonNull TransportationOrderSearchCriteria searchCriteria) {
        return transportationOrders.getAll(searchCriteria)
                .stream()
                .map(transportationOrderMapper::mapToDto)
                .collect(toList());
    }

    public TransportationOrderDto get(UUID id) {
        return transportationOrderMapper.mapToDto(transportationOrders.get(id));
    }

    public Optional<TransportationOrder> findByCode(String code) {
        TransportationOrderSearchCriteria searchCriteria = TransportationOrderSearchCriteria.builder()
                .code(code)
                .build();
        return transportationOrders.find(searchCriteria);
    }

    public Optional<TransportationOrder> findByNumber(String number) {
        TransportationOrderSearchCriteria searchCriteria = TransportationOrderSearchCriteria.builder()
                .number(number)
                .build();
        return transportationOrders.find(searchCriteria);
    }

    public Optional<TransportationOrder> find(TransportationOrderSearchCriteria searchCriteria) {
        return transportationOrders.find(searchCriteria);
    }

    @Transactional
    public TransportationOrder save(TransportationOrderDto transportationOrder) {
        PlanBatchDto planBatch = transportationOrder.getPlanBatch();

        var transportationOrderEntity = transportationOrderMapper.mapToEntity(transportationOrder);
        var planBatchEntity = planBatchMapper.mapToEntity(planBatch);

        transportationOrderEntity.setPlanBatch(planBatchEntity);

        var savedTransportationOrder = save(transportationOrderEntity);

        planBatchEntity.setTransportationOrder(savedTransportationOrder);
        planBatchService.save(planBatchEntity);

        return savedTransportationOrder;
    }

    @Transactional
    public void save(List<TransportationOrderDto> transportationOrders,
                     TransportationOrderPlacementConfig placementConfig) {
        TransportationOrder saved = null;
        LocalDate outgoingDate = LocalDate.now();

        for (TransportationOrderDto transportationOrder : transportationOrders) {
            PlanBatchDto planBatch = transportationOrder.getPlanBatch();

            if (placementConfig.getOperationType() == TransportationOrderOperationType.CREATION) {
                int serialNumber = saved != null
                        ? saved.getSerialNumber() + 1
                        : getNextSerialNumber(planBatch.getTransportationContract().getId());

                transportationOrder.setSerialNumber(serialNumber);
                transportationOrder.setNumber(generateNumber(planBatch, serialNumber,
                        placementConfig.getTransportationOrderPlacementBundle()));

                Integer outgoingNumber = saved != null
                        ? saved.getOutgoingNumber()
                        : getNextOutgoingNumber(planBatch.getCargoType());

                transportationOrder.setOutgoingNumber(outgoingNumber);
                transportationOrder.setOutgoingNumberDate(outgoingDate);
            } else if (placementConfig.getOperationType() == TransportationOrderOperationType.CORRECTION) {
                if (placementConfig.getOrderType() == MULTIPLE) {
                    var incrementedChangeNumber = getMaxChangeNumberFromRelatedOrder(transportationOrders)
                            .map(changeNumber -> changeNumber + 1)
                            .orElseThrow();

                    transportationOrder.setChangeNumber(incrementedChangeNumber);
                }
            }

            saved = save(transportationOrder);
        }
    }

    @Transactional
    public TransportationOrder save(TransportationOrder transportationOrder) {
        return transportationOrders.add(transportationOrder);
    }

    private String generateNumber(PlanBatchDto planBatch,
                                  int serialNumber,
                                  ResourceBundle transportationOrderPlacementBundle) {
        String cargoType = planBatch.getCargoType() == CargoType.OIL
                ? transportationOrderPlacementBundle.getString("oilShort")
                : transportationOrderPlacementBundle.getString("oilProductShort");

        ContractDto transportationContract = planBatch.getTransportationContract();
        String lastTwoDigitsOfYear = DateUtils.getDateFormatter(YY).format(transportationContract.getStartDate());
        String registryNumber = transportationContract.getRegistryNumber();

        String lastThreeDigitRegistryNumber = registryNumber.substring(
                Math.max(0, registryNumber.length() - 3));

        return String.format("%s%s%s-%05d", cargoType, lastTwoDigitsOfYear, lastThreeDigitRegistryNumber, serialNumber);
    }

    private Optional<Integer> getMaxChangeNumberFromRelatedOrder(List<TransportationOrderDto> orders) {
        Integer outgoingNumber = orders.stream()
                .map(TransportationOrderDto::getOutgoingNumber)
                .findAny()
                .orElseThrow();

        LocalDate outgoingNumberDate = orders.stream()
                .map(TransportationOrderDto::getOutgoingNumberDate)
                .findAny()
                .orElseThrow();

        return transportationOrders.getMaxChangeNumberFromRelatedOrder(outgoingNumber, outgoingNumberDate);
    }

    private int getNextSerialNumber(UUID transportationContractId) {
        return transportationOrders.getNextSerialNumber(transportationContractId);
    }

    private int getNextOutgoingNumber(CargoType cargoType) {
        return transportationOrders.getNextOutgoingNumber(cargoType);
    }

    public Optional<TransportationOrderDto> findLastLinkedTransportationOrder(@NonNull Integer planBatchId) {
        return transportationOrders.findLastLinkedTransportationOrder(planBatchId)
                .map(transportationOrderMapper::mapToDto);
    }

    @Transactional
    public void updateExternalCode(UUID id, String externalCode) {
        //TODO: check message order
        TransportationOrder transportationOrder = transportationOrders.get(id);
        if (transportationOrder != null) {
            transportationOrder.setRouteTelegramExternalCode(externalCode);
            transportationOrders.add(transportationOrder);
        }
    }

    @Transactional
    public void importPlacedTransportationOrders(List<TransportationOrderDto> placedOrders,
                                                 UploadDocumentDto uploadDocument) {
        publisher.publishEvent(new SaveUploadedFileEvent(uploadDocument));

        updateTransportationOrdersHeaderId(placedOrders, uploadDocument.getHeader().getId());
    }

    private void updateTransportationOrdersHeaderId(List<TransportationOrderDto> placedOrders, UUID headerId) {
        placedOrders.stream()
                .peek(order -> order.setUploadDocumentHeaderId(headerId))
                .forEach(this::save);
    }

    @Transactional
    public void exportPaymentAssignment(@NotNull UUID transportationOrderId) {
        integrationRequestService.post(DataFlow.PAYMENT_ASSIGNMENTS,
                new ExportEntity() {
                    @Override
                    public String getEntityId() {
                        return transportationOrderId.toString();
                    }

                    @Override
                    public Instant getEntityIntegrationVersion() {
                        return null;
                    }
                },
                TransportationOrderIntegrationRequestStatus::new);
    }

    @Transactional
    public void exportRouteTelegram(@NotNull UUID transportationOrderId) {
        integrationRequestService.post(DataFlow.ROUTE_TELEGRAMS,
                new ExportEntity() {
                    @Override
                    public String getEntityId() {
                        return transportationOrderId.toString();
                    }

                    @Override
                    public Instant getEntityIntegrationVersion() {
                        return null;
                    }
                },
                TransportationOrderIntegrationRequestStatus::new);
    }

    public Collection<RequestHistory> getPaymentAssignmentRequestHistory(UUID transportationOrderId) {
        Collection<String> positionIds = transportationOrders.get(transportationOrderId)
                .getServices()
                .stream()
                .flatMap(s -> s.getPayments().stream())
                .map(ServicePayment::getId)
                .filter(Objects::nonNull)
                .map(UUID::toString)
                .collect(Collectors.toList());
        return integrationRequestHistoryQuery.perform(
                String.valueOf(transportationOrderId), positionIds, DataFlow.PAYMENT_ASSIGNMENTS);
    }

    public Collection<RequestHistory> getRouteTelegramRequestHistory(UUID transportationOrderId) {
        return integrationRequestHistoryQuery.perform(String.valueOf(transportationOrderId), DataFlow.ROUTE_TELEGRAMS);
    }

    public boolean isIntegrationRequestResponseProcessable(IntegrationRequest integrationRequest,
                                                           IntegrationRequestResponse response) {
        return integrationResponseProcessableCheckQuery.perform(
                integrationRequest, response.getEntityId(), response.getMessageTimestamp());
    }

    public TransportationOrder getTransportationOrderFor(@NonNull String servicePaymentId) {
        return transportationOrders.findTransportationOrderBy(servicePaymentId)
                .orElseThrow(() -> new NoSuchElementException("Unknown service payment id " + servicePaymentId));
    }
}
