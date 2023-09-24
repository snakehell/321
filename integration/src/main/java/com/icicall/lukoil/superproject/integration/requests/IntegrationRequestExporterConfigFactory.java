package com.icicall.lukoil.superproject.integration.requests;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.integration.common.TransferDto;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportConfig;
import com.icicall.lukoil.superproject.integration.inventoryacts.ConvertInventoryToInventoryDtoStrategy;
import com.icicall.lukoil.superproject.integration.inventoryacts.InventoryActDto;
import com.icicall.lukoil.superproject.integration.paymentassignments.PaymentAssignmentDto;
import com.icicall.lukoil.superproject.integration.planbatches.ConvertPlanBatchToPlanBatchDtoStrategy;
import com.icicall.lukoil.superproject.integration.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.integration.routetelegrams.RouteTelegramDto;
import com.icicall.lukoil.superproject.integration.tankers.ConvertTankerToTankerDtoStrategy;
import com.icicall.lukoil.superproject.integration.tankers.TankerDto;
import com.icicall.lukoil.superproject.integration.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.integration.transshipmentactsadditionalinfo.ConvertTransshipmentActToTransshipmentActAdditionalInfoStrategy;
import com.icicall.lukoil.superproject.integration.transshipmentactsadditionalinfo.TransshipmentActAdditionalInfo;
import com.icicall.lukoil.superproject.integration.utils.RpcSender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotEmpty;
import java.util.Collection;
import java.util.ResourceBundle;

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
    TransportationOrderService transportationOrderService;
    TransshipmentActService transshipmentActService;
    InventoryService inventoryService;
    ConvertEntityToRequestDtoStrategy<Collection<TransshipmentActPosition>, Collection<TransshipmentActDto>>
            convertTransshipmentActPositionsToTransshipmentActDtoStrategy;
    ConvertEntityToRequestDtoStrategy<Collection<TransportationOrder>, Collection<PaymentAssignmentDto>>
            convertTransportationOrderToPaymentAssignmentDtoStrategy;
    ConvertEntityToRequestDtoStrategy<Collection<TransportationOrder>, Collection<RouteTelegramDto>>
            convertTransportationOrderToRouteTelegramDtoStrategy;
    ResourceBundle messagesBundle;
    ObjectMapper objectMapper;
    RpcSender sender;

    public ExportConfig<Collection<Tanker>, IntegrationRequest, TransferDto<Collection<TankerDto>>, Boolean>
            getTankerExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> tankerService.getRequestedEntities(object.getId()),
                (entity, exportResult) -> {},
                getConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        new ConvertTankerToTankerDtoStrategy()),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject().isEmpty()) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.TANKERS_QUEUE, requestDto);
                },
                (entity, response, exportResult) -> {
                    if (!response) {
                        exportResult.addError(messagesBundle.getString(EXPORT_DATA_ERROR));
                    }
                });
    }

    public ExportConfig<Collection<PlanBatch>, IntegrationRequest, TransferDto<Collection<PlanBatchDto>>, Boolean>
            getPlanBatchExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> planBatchService.getRequestedEntities(object.getId()),
                (entity, exportResult) -> {},
                getConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        new ConvertPlanBatchToPlanBatchDtoStrategy()),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject().isEmpty()) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.PLAN_BATCHES_QUEUE, requestDto);
                },
                (entity, response, exportResult) -> {
                    if (!response) {
                        exportResult.addError(messagesBundle.getString(EXPORT_DATA_ERROR));
                    }
                });
    }

    public ExportConfig<Collection<TransportationOrder>,
                IntegrationRequest,
                TransferDto<Collection<PaymentAssignmentDto>>,
                Boolean>
            getPaymentAssignmentExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> transportationOrderService.getRequestedEntities(object.getId()),
                (entity, exportResult) -> {},
                getConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        convertTransportationOrderToPaymentAssignmentDtoStrategy),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject().isEmpty()) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.PAYMENT_ASSIGNMENTS_QUEUE, requestDto);
                },
                (entity, response, exportResult) -> {
                    if (!response) {
                        exportResult.addError(messagesBundle.getString(EXPORT_DATA_ERROR));
                    }
                });
    }

    public ExportConfig<Collection<TransportationOrder>,
                IntegrationRequest,
                TransferDto<Collection<RouteTelegramDto>>,
                Boolean>
            getRouteTelegramExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> transportationOrderService.getRequestedEntities(object.getId()),
                (entity, exportResult) -> {},
                getConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        convertTransportationOrderToRouteTelegramDtoStrategy),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject().isEmpty()) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.ROUTE_TELEGRAMS_QUEUE, requestDto);
                },
                (entity, response, exportResult) -> {
                    if (!response) {
                        exportResult.addError(messagesBundle.getString(EXPORT_DATA_ERROR));
                    }
                });
    }

    public ExportConfig<Collection<TransshipmentActPosition>,
                IntegrationRequest,
                TransferDto<Collection<TransshipmentActDto>>,
                Boolean>
            getTransshipmentActExportConfig(@NotEmpty IntegrationRequest integrationRequest) {
        return new ExportConfig<>(
                (object, exportResult) -> transshipmentActService.getRequestedEntities(object.getId()),
                (entity, exportResult) -> {},
                getConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        convertTransshipmentActPositionsToTransshipmentActDtoStrategy),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject().isEmpty()) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.TRANSSHIPMENT_ACTS_QUEUE, requestDto);
                },
                (entity, response, exportResult) -> {
                    if (!response) {
                        exportResult.addError(messagesBundle.getString(EXPORT_DATA_ERROR));
                    }
                });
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
                getConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        new ConvertInventoryToInventoryDtoStrategy()),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject() == null) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.INVENTORY_ACTS_QUEUE, requestDto);
                },
                (entity, response, exportResult) -> {
                    if (!response) {
                        exportResult.addError(messagesBundle.getString(EXPORT_DATA_ERROR));
                    }
                });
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
                getConvertEntityToTransferDtoStrategyWrapper(integrationRequest,
                        new ConvertTransshipmentActToTransshipmentActAdditionalInfoStrategy()),
                (requestDto, exportResult) -> {
                    if (requestDto.getExportObject() == null) {
                        exportResult.skipExport("Empty export entities");
                        return false;
                    }
                    return sender.send(RabbitConfig.TRANSSHIPMENT_ACT_ADDITIONAL_INFO_QUEUE, requestDto);
                },
                (entity, response, exportResult) -> {
                    if (!response) {
                        exportResult.addError(messagesBundle.getString(EXPORT_DATA_ERROR));
                    }
                });
    }

    private <E, R> ConvertEntityToRequestDtoStrategy<E, TransferDto<R>>
            getConvertEntityToTransferDtoStrategyWrapper(IntegrationRequest integrationRequest,
                                                         ConvertEntityToRequestDtoStrategy<E, R> convertStrategy) {
        return new ConvertEntityToRequestDtoStrategyWrapper<>(integrationRequest,
                integrationRequestService,
                objectMapper,
                convertStrategy);
    }
}
