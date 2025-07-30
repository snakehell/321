package com.icicall.lukoil.superproject.integration.messages;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.routes.RouteService;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.application.shippingdocuments.freightcosts.FreightCostService;
import com.icicall.lukoil.superproject.application.shippingdocuments.servicepayments.ServicePaymentService;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatchIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.requests.DataFlow;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestResponse;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.routes.RouteIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.shipments.ShipmentIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActIntegrationRequestStatus;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.Validator;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class MessageImporter {

    Validator validator;
    ResourceBundle messagesBundle;
    @com.icicall.ideal.integrator.importer.impl.Transactional
    Importer importer;
    IntegrationRequestService integrationRequestService;
    TransshipmentActService transshipmentActService;
    InventoryService inventoryService;
    PlanBatchService planBatchService;
    ShippingDocumentService shippingDocumentService;
    ServicePaymentService servicePaymentService;
    RouteService routeService;
    TankerService tankerService;
    FreightCostService freightCostService;

    @RabbitListener(queues = RabbitConfig.INCOMING_PROCESSING_STATUSES_QUEUE, exclusive = true, concurrency = "1")
    public void doImport(ProcessingStatusMessageDto dto) {
        importer.importData(dto, buildConfig(dto));
    }

    private Config<ProcessingStatusMessageDto, IntegrationRequestResponse> buildConfig(ProcessingStatusMessageDto dto) {
        return new Config<>(DtoValidation.jsr303(validator),
                (e, b) -> null,
                IntegrationRequestResponse::new,
                (d, entity, status) -> {
                    entity.setMessageId(UUID.fromString(dto.getMessageGuid()));
                    entity.setMessageTimestamp(dto.getMessageTimestamp());
                    entity.setSystemSender(dto.getSystemSender());
                    entity.setSystemReceiver(dto.getSystemReceiver());
                    entity.setEntityId(dto.getDocumentId());
                    entity.setStatus(dto.getStatus());
                    entity.setExternalCode(dto.getDocumentNumber());
                    entity.setSerializedMessages(dto.getSerializedErrorMessages());

                    updateEntity(dto.getDataFlow(), entity, status);
                },
                (entity, status) -> Optional.of(integrationRequestService.save(entity)));
    }

    private IntegrationRequestStatus.Status resolveIntegrationRequestStatus(int processingStatus) {
        return processingStatus == 0
                ? IntegrationRequestStatus.Status.SUCCESS
                : IntegrationRequestStatus.Status.ERROR;
    }

    private Collection<DataFlow> resolveAvailableDataFlows(ProcessingStatusMessageDto.DataFlow incomingDataFlow) {
        if (incomingDataFlow == null) {
            return List.of();
        }

        return switch (incomingDataFlow) {
            case ACTS -> List.of(DataFlow.ACTS);
            case PLAN_BATCHES -> List.of(DataFlow.PLAN_BATCHES);
            case PLAN_BATCHES_LINKS -> List.of(DataFlow.PLAN_BATCHES_LINKS);
            case ROUTE_TELEGRAMS -> List.of(DataFlow.ROUTE_TELEGRAMS);
            case PAYMENT_ASSIGNMENTS -> List.of(DataFlow.PAYMENT_ASSIGNMENTS);
            case FREIGHT_COSTS -> List.of(DataFlow.FREIGHT_COSTS);
            case INVENTORY_ACTS -> List.of(DataFlow.INVENTORY_ACTS);
            case TARIFF_SECTIONS -> List.of(DataFlow.TARIFF_SECTIONS);
            case TANKERS -> List.of(DataFlow.TANKERS);
            case ACT_ADDITIONAL_DOCUMENTS -> List.of(DataFlow.ACT_ADDITIONAL_DOCUMENTS);
            case TRANSPORT_EVENT_DATES -> List.of(DataFlow.TRANSPORT_EVENT_DATES, DataFlow.ACT_TRANSPORT_EVENT_DATES);
        };
    }

    private void updateEntity(ProcessingStatusMessageDto.DataFlow incomingDataFlow,
                              IntegrationRequestResponse response,
                              Status.Builder<IntegrationRequestResponse> status) {
        IntegrationRequest integrationRequest = integrationRequestService.get(response.getMessageId());

        if (integrationRequest == null) {
            status.addValidationError(ProcessingStatusMessageDto.Fields.messageGuid,
                    format(messagesBundle.getString(UNKNOWN_OBJECT_CODE), response.getMessageId()));
            return;
        }

        DataFlow dataFlow = integrationRequest.getDataFlow();
        Collection<DataFlow> dataFlows = resolveAvailableDataFlows(incomingDataFlow);

        if (!dataFlows.contains(dataFlow)) {
            status.addValidationError(ProcessingStatusMessageDto.Fields.dataFlow,
                    format(messagesBundle.getString(UNKNOWN_OBJECT_CODE), incomingDataFlow));
            return;
        }

        switch (dataFlow) {
            case ACTS -> process(response,
                    (r) -> transshipmentActService.isIntegrationRequestResponseProcessable(integrationRequest, r),
                    transshipmentActService::updateExternalCode,
                    () -> new TransshipmentActIntegrationRequestStatus(
                            integrationRequest,
                            transshipmentActService.getTransshipmentActIdFor(response.getEntityId())),
                    status);
            case PLAN_BATCHES -> process(response,
                    (r) -> planBatchService.isIntegrationRequestResponseProcessable(integrationRequest, r),
                    (e, c) -> planBatchService.updateExternalCode(Integer.parseInt(e), c),
                    () -> new PlanBatchIntegrationRequestStatus(integrationRequest, response.getEntityId()),
                    status);
            case PLAN_BATCHES_LINKS -> process(response,
                    (r) -> planBatchService.isIntegrationRequestResponseProcessable(integrationRequest, r),
                    (e, c) -> planBatchService.updatePlanBatchLinksExternalCode(Integer.parseInt(e), c),
                    () -> new PlanBatchIntegrationRequestStatus(integrationRequest, response.getEntityId()),
                    status);
            case ROUTE_TELEGRAMS -> process(response,
                    (r) -> shippingDocumentService.isIntegrationRequestResponseProcessable(
                            integrationRequest, r),
                    (e, c) -> shippingDocumentService.updateExternalCode(UUID.fromString(e), c),
                    () -> new ShippingDocumentIntegrationRequestStatus(
                            integrationRequest, response.getEntityId()),
                    status);
            case PAYMENT_ASSIGNMENTS -> process(response,
                    (r) -> shippingDocumentService.isIntegrationRequestResponseProcessable(
                            integrationRequest, r),
                    (e, c) -> servicePaymentService.updateExternalCode(UUID.fromString(e), c),
                    () -> new ShippingDocumentIntegrationRequestStatus(
                            integrationRequest,
                            shippingDocumentService.getShippingDocumentFor(response.getEntityId())),
                    status);
            case FREIGHT_COSTS -> process(response,
                    (r) -> shippingDocumentService.isIntegrationRequestResponseProcessable(
                            integrationRequest, r),
                    (e, c) -> freightCostService.updateExternalCode(UUID.fromString(e), c),
                    () -> new ShippingDocumentIntegrationRequestStatus(
                            integrationRequest,
                            shippingDocumentService.getShippingDocumentFor(response.getEntityId())),
                    status);
            case INVENTORY_ACTS -> process(response,
                    (r) -> inventoryService.isIntegrationRequestResponseProcessable(integrationRequest, r),
                    (e, c) -> inventoryService.updateExternalCode(UUID.fromString(e), c),
                    () -> new InventoryIntegrationRequestStatus(
                            integrationRequest, inventoryService.getInventoryFor(response.getEntityId())),
                    status);
            case TARIFF_SECTIONS -> process(response,
                    (r) -> routeService.isIntegrationRequestResponseProcessable(integrationRequest, r),
                    (e, c) -> {},
                    () -> new RouteIntegrationRequestStatus(
                            integrationRequest,
                            routeService.getRouteByTariffSection(response.getEntityId())),
                    status);
            case TANKERS -> process(response,
                    (r) -> tankerService.isIntegrationRequestResponseProcessable(integrationRequest, r),
                    (e, c) -> {},
                    () -> new TankerIntegrationRequestStatus(integrationRequest, response.getEntityId()),
                    status);
            case ACT_ADDITIONAL_DOCUMENTS, ACT_TRANSPORT_EVENT_DATES -> process(response,
                    (r) -> false,
                    (e, c) -> {},
                    () -> new TransshipmentActIntegrationRequestStatus(integrationRequest, response.getEntityId()),
                    status);
            case TRANSPORT_EVENT_DATES -> process(response,
                    (r) -> false,
                    (e, c) -> {},
                    () -> new ShipmentIntegrationRequestStatus(integrationRequest, response.getEntityId()),
                    status);
            default -> { }
        }
    }

    private void process(IntegrationRequestResponse response,
                         Function<IntegrationRequestResponse, Boolean> integrationRequestResponseValidator,
                         BiConsumer<String, String> entityUpdater,
                         Supplier<IntegrationRequestStatus> integrationRequestStatusSupplier,
                         Status.Builder<IntegrationRequestResponse> status) {
        log.debug("process start");
        if (integrationRequestResponseValidator.apply(response)) {
            entityUpdater.accept(response.getEntityId(), response.getExternalCode());
        }
        addIntegrationRequestStatus(integrationRequestStatusSupplier, response);
        log.debug("process done");
    }

    private void addIntegrationRequestStatus(Supplier<IntegrationRequestStatus> integrationRequestStatusSupplier,
                                             IntegrationRequestResponse integrationRequestResponse) {
        IntegrationRequestStatus integrationRequestStatus = integrationRequestStatusSupplier.get();

        integrationRequestStatus.setAnsweredEntityId(integrationRequestResponse.getEntityId());
        integrationRequestStatus.setAnsweredTimestamp(integrationRequestResponse.getMessageTimestamp());
        integrationRequestStatus.setExternalCode(integrationRequestResponse.getExternalCode());
        integrationRequestStatus.setStatus(resolveIntegrationRequestStatus(integrationRequestResponse.getStatus()));
        integrationRequestStatus.setMessage(integrationRequestResponse.getSerializedMessages());

        integrationRequestService.save(integrationRequestStatus);
    }
}
