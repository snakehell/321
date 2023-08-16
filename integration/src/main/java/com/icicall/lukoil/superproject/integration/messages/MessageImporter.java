package com.icicall.lukoil.superproject.integration.messages;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.application.outboundmessages.OutboundMessageService;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.application.transportationorders.servicepayments.ServicePaymentService;
import com.icicall.lukoil.superproject.application.transshipmentacts.StTransshipmentActService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.domain.main.messages.Response;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.Validator;

import java.util.Optional;
import java.util.UUID;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class MessageImporter {

    Validator validator;
    OutboundMessageService service;
    @com.icicall.ideal.integrator.importer.impl.Transactional
    Importer importer;
    IntegrationRequestService integrationRequestService;
    StTransshipmentActService stTransshipmentActService;
    TransshipmentActService transshipmentActService;
    InventoryService inventoryService;
    PlanBatchService planBatchService;
    TransportationOrderService transportationOrderService;
    ServicePaymentService servicePaymentService;

    @RabbitListener(queues = RabbitConfig.INCOMING_PROCESSING_STATUSES_QUEUE)
    public void doImport(ProcessingStatusMessageDto dto) {
        importer.importData(dto, buildConfig(dto));
    }

    private Config<ProcessingStatusMessageDto, Response> buildConfig(ProcessingStatusMessageDto dto) {
        return new Config<>(DtoValidation.jsr303(validator),
                (e, b) -> null,
                Response::new,
                (d, entity, status) -> {
                    entity.setMessageId(UUID.fromString(dto.getMessageGuid()));
                    entity.setMessageTimestamp(dto.getMessageTimestamp());
                    entity.setSystemSender(dto.getSystemSender());
                    entity.setSystemReceiver(dto.getSystemReceiver());
                    entity.setEntityId(dto.getDocumentId());
                    entity.setStatus(dto.getStatus());
                    entity.setExternalCode(dto.getDocumentNumber());
                    entity.setSerializedMessages(dto.getSerializedErrorMessages());

                    updateEntity(dto);
                },
                (entity, status) -> {
                    integrationRequestService.addIntegrationStatus(entity.getMessageId(),
                            resolveIntegrationRequestStatus(entity.getStatus()),
                            entity.getSerializedMessages());
                    return Optional.of(service.save(entity));
                });
    }

    private IntegrationRequestStatus.Status resolveIntegrationRequestStatus(int processingStatus) {
        return processingStatus == 0
                ? IntegrationRequestStatus.Status.SUCCESS
                : IntegrationRequestStatus.Status.ERROR;
    }

    private void updateEntity(ProcessingStatusMessageDto dto) {
        switch (dto.getDataFlow()) {
            case ACTS:
                stTransshipmentActService.updateExternalCode(UUID.fromString(dto.getDocumentId()),
                        dto.getDocumentNumber());
                transshipmentActService.updateExternalCode(dto.getDocumentId(), dto.getDocumentNumber());
                break;
            case PLAN_BATCHES:
                planBatchService.updateExternalCode(Integer.parseInt(dto.getDocumentId()), dto.getDocumentNumber());
                break;
            case ROUTE_TELEGRAMS:
                transportationOrderService.updateExternalCode(UUID.fromString(dto.getDocumentId()),
                        dto.getDocumentNumber());
                break;
            case PAYMENT_ASSIGNMENTS:
                servicePaymentService.updateExternalCode(UUID.fromString(dto.getDocumentId()), dto.getDocumentNumber());
                break;
            case INVENTORY_ACTS:
                inventoryService.updateExternalCode(UUID.fromString(dto.getDocumentId()), dto.getDocumentNumber());
                break;
            default:
        }
    }
}
