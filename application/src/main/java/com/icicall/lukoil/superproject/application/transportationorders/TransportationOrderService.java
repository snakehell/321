package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchMapper;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.requests.IntegrationResponseProcessableCheckQuery;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.application.uploads.SaveUploadedFileEvent;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestResponse;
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
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderService {
    RequestedEntitiesFindQuery<TransportationOrder> requestedEntitiesFindQuery;
    IntegrationResponseProcessableCheckQuery<TransportationOrder> integrationResponseProcessableCheckQuery;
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
    public void save(TransportationOrderDto transportationOrder) {
        PlanBatchDto planBatch = transportationOrder.getPlanBatch();

        var transportationOrderEntity = transportationOrderMapper.mapToEntity(transportationOrder);
        var planBatchEntity = planBatchMapper.mapToEntity(planBatch);

        transportationOrderEntity.setPlanBatch(planBatchEntity);

        var savedTransportationOrder = save(transportationOrderEntity);

        planBatchEntity.setTransportationOrder(savedTransportationOrder);
        planBatchService.save(planBatchEntity);
    }

    @Transactional
    public TransportationOrder save(TransportationOrder transportationOrder) {
        return transportationOrders.add(transportationOrder);
    }

    public int getNextSerialNumber(UUID transportationContractId) {
        return transportationOrders.getNextSerialNumber(transportationContractId);
    }

    public int getNextOutgoingNumber(CargoType cargoType) {
        return transportationOrders.getNextOutgoingNumber(cargoType);
    }

    public Optional<TransportationOrderDto> findLastLinkedTransportationOrder(@NonNull Integer planBatchId) {
        return transportationOrders.findLastLinkedTransportationOrder(planBatchId)
                .map(transportationOrderMapper::mapToDto);
    }

    public TransportationOrderDto getByChangeNumber(@NonNull Integer planBatchId,
                                                    @NonNull Integer changeNumber) {
        if (changeNumber < 0) {
            return null;
        }

        return transportationOrderMapper.mapToDto(transportationOrders.getByChangeNumber(planBatchId, changeNumber));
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
