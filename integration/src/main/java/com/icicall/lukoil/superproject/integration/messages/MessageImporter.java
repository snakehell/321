package com.icicall.lukoil.superproject.integration.messages;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.application.transportationorders.servicepayments.ServicePaymentService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatchIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestResponse;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrderIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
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

import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class MessageImporter {

    Validator validator;
    @com.icicall.ideal.integrator.importer.impl.Transactional
    Importer importer;
    IntegrationRequestService integrationRequestService;
    TransshipmentActService transshipmentActService;
    InventoryService inventoryService;
    PlanBatchService planBatchService;
    TransportationOrderService transportationOrderService;
    ServicePaymentService servicePaymentService;

    @RabbitListener(queues = RabbitConfig.INCOMING_PROCESSING_STATUSES_QUEUE)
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

    private void updateEntity(ProcessingStatusMessageDto.DataFlow dataFlow,
                              IntegrationRequestResponse response,
                              Status.Builder<IntegrationRequestResponse> status) {
        IntegrationRequest integrationRequest = integrationRequestService.get(response.getMessageId());

        switch (dataFlow) {
            case ACTS:
                TransshipmentAct updatedAct = transshipmentActService.updateExternalCode(
                        response.getEntityId(), response.getExternalCode());
                addIntegrationRequestStatus(
                        () -> new TransshipmentActIntegrationRequestStatus(integrationRequest, updatedAct),
                        response);
                break;
            case PLAN_BATCHES:
                planBatchService.updateExternalCode(
                        Integer.parseInt(response.getEntityId()), response.getExternalCode());
                addIntegrationRequestStatus(
                        () -> new PlanBatchIntegrationRequestStatus(integrationRequest, response.getEntityId()),
                        response);
                break;
            case ROUTE_TELEGRAMS:
                transportationOrderService.updateExternalCode(
                        UUID.fromString(response.getEntityId()), response.getExternalCode());
                addIntegrationRequestStatus(
                        () -> new TransportationOrderIntegrationRequestStatus(
                                integrationRequest, response.getEntityId()),
                        response);
                break;
            case PAYMENT_ASSIGNMENTS:
                servicePaymentService.updateExternalCode(
                        UUID.fromString(response.getEntityId()), response.getExternalCode());
                addIntegrationRequestStatus(
                        () -> new TransportationOrderIntegrationRequestStatus(
                                integrationRequest, response.getEntityId()),
                        response);
                break;
            case INVENTORY_ACTS:
                inventoryService.updateExternalCode(
                        UUID.fromString(response.getEntityId()), response.getExternalCode());
                addIntegrationRequestStatus(
                        () -> new InventoryIntegrationRequestStatus(integrationRequest, response.getEntityId()),
                        response);
                break;
            default:
        }
    }

    private void addIntegrationRequestStatus(Supplier<IntegrationRequestStatus> integrationRequestStatusSupplier,
                                             IntegrationRequestResponse integrationRequestResponse) {
        IntegrationRequestStatus integrationRequestStatus = integrationRequestStatusSupplier.get();

        integrationRequestStatus.setAnsweredEntityId(integrationRequestStatus.getEntityId());
        integrationRequestStatus.setExternalCode(integrationRequestResponse.getExternalCode());
        integrationRequestStatus.setStatus(resolveIntegrationRequestStatus(integrationRequestResponse.getStatus()));
        integrationRequestStatus.setMessage(integrationRequestResponse.getSerializedMessages());

        integrationRequestService.save(integrationRequestStatus);
    }
}
