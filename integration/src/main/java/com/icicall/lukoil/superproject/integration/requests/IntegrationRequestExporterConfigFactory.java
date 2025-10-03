package com.icicall.lukoil.superproject.integration.requests;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.reconciliations.ReconciliationService;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.routes.RouteService;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatchIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.reconciliations.Reconciliation;
import com.icicall.lukoil.superproject.domain.main.reconciliations.ReconciliationIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.domain.main.routes.RouteIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.shipments.ShipmentIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.utils.TransportEventDatesInfoContent;
import com.icicall.lukoil.superproject.integration.common.TransferDto;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.EntityValidationStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportConfig;
import com.icicall.lukoil.superproject.integration.exporter.ResponseHandleStrategy;
import com.icicall.lukoil.superproject.integration.externallinkeddocumentsrequests.ExternalLinkedDocumentsRequestDto;
import com.icicall.lukoil.superproject.integration.inventoryacts.InventoryActDto;
import com.icicall.lukoil.superproject.integration.planbatches.ConvertPlanBatchToPlanBatchDtoStrategy;
import com.icicall.lukoil.superproject.integration.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.integration.planbatchlinks.PlanBatchLink;
import com.icicall.lukoil.superproject.integration.reconciliations.ReconciliationDto;
import com.icicall.lukoil.superproject.integration.shipments.ConvertToTransportEventDateDtoStrategy;
import com.icicall.lukoil.superproject.integration.shipments.TransportEventDateDto;
import com.icicall.lukoil.superproject.integration.shippingdocuments.freightcosts.FreightCostDto;
import com.icicall.lukoil.superproject.integration.shippingdocuments.paymentassignments.PaymentAssignmentDto;
import com.icicall.lukoil.superproject.integration.shippingdocuments.routetelegrams.RouteTelegramDto;
import com.icicall.lukoil.superproject.integration.tankerloadpositions.ConvertTankerLoadToTankerLoadDtoStrategy;
import com.icicall.lukoil.superproject.integration.tankerloadpositions.TankerloadDto;
import com.icicall.lukoil.superproject.integration.tankers.ConvertTankerToTankerDtoStrategy;
import com.icicall.lukoil.superproject.integration.tankers.TankerDto;
import com.icicall.lukoil.superproject.integration.tariffsections.ConvertRouteToTariffSectionDtoStrategy;
import com.icicall.lukoil.superproject.integration.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.integration.transshipmentacts.out.TransshipmentActDto;
import com.icicall.lukoil.superproject.integration.transshipmentactsadditionalinfo.ConvertTransshipmentActToTransshipmentActAdditionalInfoStrategy;
import com.icicall.lukoil.superproject.integration.transshipmentactsadditionalinfo.TransshipmentActAdditionalInfo;
import com.icicall.lukoil.superproject.integration.utils.RpcSender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotEmpty;
import java.util.Collection;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.FAILED_TRANSFER;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.SENT;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.SKIPPED_TRANSFER;
import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.EXPORT_DATA_ERROR;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class IntegrationRequestExporterConfigFactory {
    IntegrationRequestService integrationRequestService;
    TankerService tankerService;
    PlanBatchService planBatchService;
    ShippingDocumentService shippingDocumentService;
    TransshipmentActService transshipmentActService;
    InventoryService inventoryService;
    RouteService routeService;
    ReconciliationService reconciliationService;
    TankerloadService tankerloadService;
    ShipmentService shipmentService;
    ConvertEntityToRequestDtoStrategy<Collection<TransshipmentActPosition>, Collection<TransshipmentActDto>>
            convertTransshipmentActPositionsToTransshipmentActDtoStrategy;
    ConvertEntityToRequestDtoStrategy<Collection<TransshipmentAct>, Collection<ExternalLinkedDocumentsRequestDto>>
            convertTransshipmentActToExternalLinkedDocumentsRequestStrategy;
    ConvertEntityToRequestDtoStrategy<Collection<ShippingDocument>, Collection<ExternalLinkedDocumentsRequestDto>>
            convertFreightCostsToExternalLinkedDocumentsRequestStrategy;
    ConvertEntityToRequestDtoStrategy<Collection<Inventory>, Collection<ExternalLinkedDocumentsRequestDto>>
            convertInventoryToExternalLinkedDocumentsRequestStrategy;
    EntityValidationStrategy<TransshipmentActPosition> asTransshipmentActPositionValidationStrategy;
    @Qualifier("shippingDocumentToPaymentAssignment")
    EntityValidationStrategy<ShippingDocument> asPaymentAssignmentValidationStrategy;
    ConvertEntityToRequestDtoStrategy<Collection<ShippingDocument>, Collection<PaymentAssignmentDto>>
            convertShippingDocumentToPaymentAssignmentDtoStrategy;
    @Qualifier("shippingDocumentToRouteTelegram")
    EntityValidationStrategy<ShippingDocument> asRouteTelegramValidationStrategy;
    ConvertEntityToRequestDtoStrategy<Collection<ShippingDocument>, Collection<RouteTelegramDto>>
            converShippingDocumentToRouteTelegramDtoStrategy;
    ConvertEntityToRequestDtoStrategy<Collection<PlanBatch>, Collection<PlanBatchLink>>
            convertPlanBatchToPlanBatchLinkStrategy;
    ConvertEntityToRequestDtoStrategy<Collection<ShippingDocument>, Collection<FreightCostDto>>
            convertTransportationOrderToFreightCostDtoStrategy;
    @Qualifier("shippingDocumentToFreightCost")
    EntityValidationStrategy<ShippingDocument> asFreightCostValidationStrategy;
    ConvertEntityToRequestDtoStrategy<Reconciliation, ReconciliationDto>
            convertReconciliationToReconciliationDtoStrategy;

    ConvertEntityToRequestDtoStrategy<Inventory, InventoryActDto> convertInventoryToInventoryDtoStrategy;
    ResourceBundle messagesBundle;
    ObjectMapper objectMapper;
    RpcSender sender;

    public ExportConfig<Collection<Tanker>, IntegrationRequest, TransferDto<Collection<TankerDto>>, Boolean>
            getTankerExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> tankerService.getRequestedEntities(object.getId()),
                (entity, exportResult) -> {},
                buildConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        new ConvertTankerToTankerDtoStrategy()),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject().isEmpty()) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.TANKERS_QUEUE, requestDto);
                },
                buildResponseHandleStrategy(Function.identity(),
                        (e) -> new TankerIntegrationRequestStatus(integrationRequest, e)));
    }

    public ExportConfig<Collection<PlanBatch>, IntegrationRequest, TransferDto<Collection<PlanBatchDto>>, Boolean>
            getPlanBatchExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> planBatchService.getRequestedEntities(object.getId()),
                (entity, exportResult) -> {},
                buildConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        new ConvertPlanBatchToPlanBatchDtoStrategy()),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject().isEmpty()) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.PLAN_BATCHES_QUEUE, requestDto);
                },
                buildResponseHandleStrategy(Function.identity(),
                        (e) -> new PlanBatchIntegrationRequestStatus(integrationRequest, e)));
    }

    public ExportConfig<Collection<PlanBatch>, IntegrationRequest, TransferDto<Collection<PlanBatchLink>>, Boolean>
            getPlanBatchLinkExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> planBatchService.getRequestedEntities(object.getId()),
                (entity, exportResult) -> {},
                buildConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        convertPlanBatchToPlanBatchLinkStrategy),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject().isEmpty()) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.PLAN_BATCH_LINKS_QUEUE, requestDto);
                },
                buildResponseHandleStrategy(Function.identity(),
                        (e) -> new PlanBatchIntegrationRequestStatus(integrationRequest, e)));
    }

    public ExportConfig<Collection<ShippingDocument>,
                IntegrationRequest,
                TransferDto<Collection<PaymentAssignmentDto>>,
                Boolean>
            getPaymentAssignmentExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> shippingDocumentService.getRequestedEntities(object.getId()),
                buildEntityValidationStrategy(asPaymentAssignmentValidationStrategy,
                        Function.identity(),
                        (e) -> new ShippingDocumentIntegrationRequestStatus(integrationRequest, e)),
                buildConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        convertShippingDocumentToPaymentAssignmentDtoStrategy),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject().isEmpty()) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.PAYMENT_ASSIGNMENTS_QUEUE, requestDto);
                },
                buildResponseHandleStrategy(Function.identity(),
                        (e) -> new ShippingDocumentIntegrationRequestStatus(integrationRequest, e)));
    }

    public ExportConfig<Collection<ShippingDocument>,
                IntegrationRequest,
                TransferDto<Collection<RouteTelegramDto>>,
                Boolean>
            getRouteTelegramExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> shippingDocumentService.getRequestedEntities(object.getId()),
                buildEntityValidationStrategy(asRouteTelegramValidationStrategy,
                        Function.identity(),
                        (e) -> new ShippingDocumentIntegrationRequestStatus(integrationRequest, e)),
                buildConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        converShippingDocumentToRouteTelegramDtoStrategy),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject().isEmpty()) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.ROUTE_TELEGRAMS_QUEUE, requestDto);
                },
                buildResponseHandleStrategy(Function.identity(),
                        (e) -> new ShippingDocumentIntegrationRequestStatus(integrationRequest, e)));
    }

    public ExportConfig<Collection<ShippingDocument>,
                IntegrationRequest,
                TransferDto<Collection<FreightCostDto>>,
                Boolean>
            getFreightCostExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> shippingDocumentService.getRequestedEntities(object.getId()),
                buildEntityValidationStrategy(asFreightCostValidationStrategy,
                        Function.identity(),
                        (e) -> new ShippingDocumentIntegrationRequestStatus(integrationRequest, e)),
                buildConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        convertTransportationOrderToFreightCostDtoStrategy),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject().isEmpty()) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.FREIGHT_COSTS_QUEUE, requestDto);
                },
                buildResponseHandleStrategy(Function.identity(),
                        (e) -> new ShippingDocumentIntegrationRequestStatus(integrationRequest, e)));
    }

    public ExportConfig<Collection<TransshipmentActPosition>,
                IntegrationRequest,
                TransferDto<Collection<TransshipmentActDto>>,
                Boolean>
            getTransshipmentActExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> transshipmentActService.getRequestedEntities(object.getId()),
                buildEntityValidationStrategy(asTransshipmentActPositionValidationStrategy,
                        Function.identity(),
                        (e) -> new TransshipmentActIntegrationRequestStatus(
                                integrationRequest, e.getTransshipmentAct())),
                buildConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        convertTransshipmentActPositionsToTransshipmentActDtoStrategy),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject().isEmpty()) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.TRANSSHIPMENT_ACTS_QUEUE, requestDto);
                },
                buildResponseHandleStrategy(e -> e.stream()
                                .map(TransshipmentActPosition::getTransshipmentAct)
                                .distinct()
                                .collect(Collectors.toList()),
                        (e) -> new TransshipmentActIntegrationRequestStatus(integrationRequest, e)));
    }

    public ExportConfig<Inventory, IntegrationRequest, TransferDto<InventoryActDto>, Boolean>
            getInventoryActExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> inventoryService.getRequestedEntity(object.getId())
                        .orElseGet(() -> {
                            exportResult.skipExport("Empty export entities");
                            return null;
                        }),
                (entity, exportResult) -> {},
                buildConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        convertInventoryToInventoryDtoStrategy),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject() == null) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.INVENTORY_ACTS_QUEUE, requestDto);
                },
                (buildResponseHandleStrategy(List::of,
                        (e) -> new InventoryIntegrationRequestStatus(integrationRequest, e))));
    }

    public ExportConfig<TransshipmentAct, IntegrationRequest, TransferDto<TransshipmentActAdditionalInfo>, Boolean>
            getTransshipmentActAdditionalInfoConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> transshipmentActService.findRequestedEntity(object.getId())
                        .filter(a -> !CollectionUtils.isEmpty(a.getAdditionalDocuments()))
                        .orElseGet(() -> {
                            exportResult.skipExport("Empty export entities");
                            return null;
                        }),
                (entity, exportResult) -> {},
                buildConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        new ConvertTransshipmentActToTransshipmentActAdditionalInfoStrategy()),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject() == null) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.TRANSSHIPMENT_ACT_ADDITIONAL_INFO_QUEUE, requestDto);
                },
                buildResponseHandleStrategy(List::of,
                        (e) -> new TransshipmentActIntegrationRequestStatus(integrationRequest, e)));
    }

    public ExportConfig<Collection<Route>, IntegrationRequest, TransferDto<Collection<TariffSectionDto>>, Boolean>
            getRouteExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> routeService.getRequestedEntities(object.getId()),
                (entity, exportResult) -> {},
                buildConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        new ConvertRouteToTariffSectionDtoStrategy()),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject() == null) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.TARIFF_SECTIONS_QUEUE, requestDto);
                },
                buildResponseHandleStrategy(Function.identity(),
                        (e) -> new RouteIntegrationRequestStatus(integrationRequest, e)));
    }

    public ExportConfig<Reconciliation, IntegrationRequest, TransferDto<ReconciliationDto>, Boolean>
            getReconciliationExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> reconciliationService.getRequestedEntity(object.getId())
                        .orElseGet(() -> {
                            exportResult.skipExport("Empty export entities");
                            return null;
                        }),
                (entity, exportResult) -> {
                    if (entity.isSuspended()) {
                        val message = "Reconciliation is suspended";

                        ReconciliationIntegrationRequestStatus integrationRequestStatus =
                                new ReconciliationIntegrationRequestStatus(integrationRequest, entity);
                        integrationRequestStatus.setStatus(SKIPPED_TRANSFER);
                        integrationRequestStatus.setMessage(message);
                        integrationRequestService.save(integrationRequestStatus);

                        exportResult.skipExport(message);
                    }
                },
                buildConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        convertReconciliationToReconciliationDtoStrategy),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject() == null) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.RECONCILIATION_QUEUE, requestDto);
                },
                (buildResponseHandleStrategy(List::of,
                        (e) -> new ReconciliationIntegrationRequestStatus(integrationRequest, e))));
    }

    public ExportConfig<Tankerload, IntegrationRequest, TankerloadDto, Boolean>
            getTankerloadExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> tankerloadService.getRequestedEntity(object.getId()).orElse(null),
                (entity, exportResult) -> {
                },
                new ConvertTankerLoadToTankerLoadDtoStrategy(),
                (requestDto, exportResult) -> {
                    if (requestDto == null) {
                        exportResult.skipExport("Empty export entity");
                        return false;
                    }
                    return sender.send(RabbitConfig.TANKERLOADS_QUEUE, requestDto);
                },
                buildResponseHandleStrategy(List::of,
                        (e) -> new TankerloadIntegrationRequestStatus(integrationRequest, e)));
    }

    public ExportConfig<Collection<TransshipmentAct>, IntegrationRequest,
            TransferDto<Collection<ExternalLinkedDocumentsRequestDto>>, Boolean>
            getActsExternalLinkedDocumentsRequestExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> transshipmentActService.getTransshipmentActRequestedEntities(object.getId()),
                (entity, exportResult) -> {},
                buildConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        convertTransshipmentActToExternalLinkedDocumentsRequestStrategy),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject().isEmpty()) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.EXTERNAL_LINKED_DOCUMENTS_REQUEST_QUEUE, requestDto);
                },
                buildResponseHandleStrategy(Function.identity(),
                        (e) -> new TransshipmentActIntegrationRequestStatus(integrationRequest, e)));
    }

    public ExportConfig<Collection<ShippingDocument>, IntegrationRequest,
            TransferDto<Collection<ExternalLinkedDocumentsRequestDto>>, Boolean>
            getFreightCostsExternalLinkedDocumentsRequestExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> shippingDocumentService.getRequestedEntities(object.getId()),
                (entity, exportResult) -> {},
                buildConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        convertFreightCostsToExternalLinkedDocumentsRequestStrategy),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject().isEmpty()) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.EXTERNAL_LINKED_DOCUMENTS_REQUEST_QUEUE, requestDto);
                },
                buildResponseHandleStrategy(Function.identity(),
                        (e) -> new ShippingDocumentIntegrationRequestStatus(integrationRequest, e)));
    }

    public ExportConfig<Collection<Inventory>, IntegrationRequest,
            TransferDto<Collection<ExternalLinkedDocumentsRequestDto>>, Boolean>
            getInventoriesExternalLinkedDocumentsRequestExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> inventoryService.getRequestedEntities(object.getId()),
                (entity, exportResult) -> {},
                buildConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        convertInventoryToExternalLinkedDocumentsRequestStrategy),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject().isEmpty()) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.EXTERNAL_LINKED_DOCUMENTS_REQUEST_QUEUE, requestDto);
                },
                buildResponseHandleStrategy(Function.identity(),
                        (e) -> new InventoryIntegrationRequestStatus(integrationRequest, e)));
    }

    public ExportConfig<Collection<TransportEventDatesInfoContent>, IntegrationRequest,
            TransferDto<Collection<TransportEventDateDto>>, Boolean>
            getTransportEventDateExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) ->
                        shipmentService.getTransportEventDatesInfoDatesRequestedEntities(object.getId()),
                (entity, exportResult) -> {},
                buildConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        new ConvertToTransportEventDateDtoStrategy()),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject().isEmpty()) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.TRANSPORT_EVENT_DATES_QUEUE, requestDto);
                },
                buildResponseHandleStrategy(Function.identity(),
                        (e) -> new ShipmentIntegrationRequestStatus(integrationRequest, String.valueOf(e.getId()))));
    }

    public ExportConfig<Collection<TransportEventDatesInfoContent>, IntegrationRequest,
            TransferDto<Collection<TransportEventDateDto>>, Boolean>
            getActTransportEventDateExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) ->
                        transshipmentActService.getTransportEventDatesInfoDatesRequestedEntities(object.getId()),
                (entity, exportResult) -> {},
                buildConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        new ConvertToTransportEventDateDtoStrategy()),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject().isEmpty()) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.TRANSPORT_EVENT_DATES_QUEUE, requestDto);
                },
                buildResponseHandleStrategy(Function.identity(),
                        (e) -> new TransshipmentActIntegrationRequestStatus(integrationRequest, e.getId())));
    }

    private <E, R> ConvertEntityToRequestDtoStrategy<E, TransferDto<R>>
            buildConvertEntityToTransferDtoStrategyWrapper(IntegrationRequest integrationRequest,
                                                           ConvertEntityToRequestDtoStrategy<E, R> convertStrategy) {
        return new ConvertEntityToRequestDtoStrategyWrapper<>(integrationRequest,
                integrationRequestService,
                objectMapper,
                convertStrategy);
    }

    private <E, T> EntityValidationStrategy<E> buildEntityValidationStrategy(
            EntityValidationStrategy<T> validationStrategy,
            Function<E, Collection<T>> entityCollectionMapper,
            Function<T, IntegrationRequestStatus> integrationRequestStatusProducer) {
        return new EntityValidationStrategyCollectionWrapper<>(integrationRequestService,
                entityCollectionMapper,
                validationStrategy,
                integrationRequestStatusProducer);
    }

    private <E, T> ResponseHandleStrategy<E, Boolean> buildResponseHandleStrategy(
            Function<E, Collection<T>> entityCollectionMapper,
            Function<T, IntegrationRequestStatus> integrationRequestStatusProducer) {
        return (entity, response, exportResult) -> {
            if (response) {
                entityCollectionMapper.apply(entity)
                        .forEach(t -> {
                            IntegrationRequestStatus integrationRequestStatus =
                                    integrationRequestStatusProducer.apply(t);
                            integrationRequestStatus.setStatus(SENT);

                            integrationRequestService.save(integrationRequestStatus);
                        });
            } else {
                String message = messagesBundle.getString(EXPORT_DATA_ERROR);
                exportResult.addError(message);
                entityCollectionMapper.apply(entity)
                        .forEach(t -> {
                            IntegrationRequestStatus integrationRequestStatus =
                                    integrationRequestStatusProducer.apply(t);
                            integrationRequestStatus.setStatus(FAILED_TRANSFER);
                            integrationRequestStatus.setMessage(message);

                            integrationRequestService.save(integrationRequestStatus);
                        });
            }
        };
    }
}
