package com.icicall.lukoil.superproject.integration.requests;

import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.domain.main.requests.DataFlow;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.exporter.Exporter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotEmpty;
import java.util.UUID;

import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.FAILED_TRANSFER;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.SENT;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.SKIPPED_TRANSFER;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.UNKNOWN;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class IntegrationRequestExporter {
    @Value("${integration.system.receiver.lukoil}")
    String systemReceiverLukoil;
    @Value("${integration.system.receiver.ngdo}")
    String tankerSystemReceiverNgdo;
    @Value("${integration.system.sender}")
    String systemSender;

    IntegrationRequestExporterConfigFactory configFactory;
    IntegrationRequestService integrationRequestService;
    Exporter exporter;

    public ExportResult<IntegrationRequest> export(@NotEmpty UUID integrationRequestId) {
        IntegrationRequest integrationRequest = integrationRequestService.get(integrationRequestId);
        DataFlow dataFlow = integrationRequest.getDataFlow();
        ExportResult<IntegrationRequest> exportResult;

        if (dataFlow == DataFlow.TANKERS) {
            integrationRequest = completeRequest(integrationRequest, systemReceiverLukoil, tankerSystemReceiverNgdo);
            exportResult = exporter.export(integrationRequest, configFactory.getTankerExportConfig(integrationRequest));
        } else if (dataFlow == DataFlow.PLAN_BATCHES) {
            integrationRequest = completeRequest(integrationRequest, systemReceiverLukoil);
            exportResult = exporter.export(integrationRequest,
                    configFactory.getPlanBatchExportConfig(integrationRequest));
        } else if (dataFlow == DataFlow.PLAN_BATCHES_LINKS) {
            integrationRequest = completeRequest(integrationRequest, systemReceiverLukoil);
            exportResult = exporter.export(integrationRequest,
                    configFactory.getPlanBatchLinkExportConfig(integrationRequest));
        } else if (dataFlow == DataFlow.PAYMENT_ASSIGNMENTS) {
            integrationRequest = completeRequest(integrationRequest, systemReceiverLukoil);
            exportResult = exporter.export(integrationRequest,
                    configFactory.getPaymentAssignmentExportConfig(integrationRequest));
        } else if (dataFlow == DataFlow.ROUTE_TELEGRAMS) {
            integrationRequest = completeRequest(integrationRequest, systemReceiverLukoil);
            exportResult = exporter.export(integrationRequest,
                    configFactory.getRouteTelegramExportConfig(integrationRequest));
        } else if (dataFlow == DataFlow.FREIGHT_COSTS) {
            integrationRequest = completeRequest(integrationRequest, systemReceiverLukoil);
            exportResult = exporter.export(integrationRequest,
                    configFactory.getFreightCostExportConfig(integrationRequest));
        } else if (dataFlow == DataFlow.ACTS) {
            integrationRequest = completeRequest(integrationRequest, systemReceiverLukoil);
            exportResult = exporter.export(integrationRequest,
                    configFactory.getTransshipmentActExportConfig(integrationRequest));
        } else if (dataFlow == DataFlow.INVENTORY_ACTS) {
            integrationRequest = completeRequest(integrationRequest, systemReceiverLukoil);
            exportResult = exporter.export(integrationRequest,
                    configFactory.getInventoryActExportConfig(integrationRequest));
        } else if (dataFlow == DataFlow.ACT_ADDITIONAL_DOCUMENTS) {
            integrationRequest = completeRequest(integrationRequest, systemReceiverLukoil);
            exportResult = exporter.export(integrationRequest,
                    configFactory.getTransshipmentActAdditionalInfoConfig(integrationRequest));
        } else if (dataFlow == DataFlow.TARIFF_SECTIONS) {
            integrationRequest = completeRequest(integrationRequest, systemReceiverLukoil);
            exportResult = exporter.export(integrationRequest, configFactory.getRouteExportConfig(integrationRequest));
        } else if (dataFlow == DataFlow.RECONCILIATIONS) {
            integrationRequest = completeRequest(integrationRequest, systemReceiverLukoil);
            exportResult = exporter.export(integrationRequest,
                    configFactory.getReconciliationExportConfig(integrationRequest));
        } else if (dataFlow == DataFlow.TANKERLOADS) {
            exportResult = exporter.export(integrationRequest,
                    configFactory.getTankerloadExportConfig(integrationRequest));
        } else if (dataFlow == DataFlow.ACT_EXTERNAL_LINKED_DOCUMENTS_REQUEST) {
            integrationRequest = completeRequest(integrationRequest, systemReceiverLukoil);
            exportResult = exporter.export(integrationRequest,
                    configFactory.getActsExternalLinkedDocumentsRequestExportConfig(integrationRequest));
        } else if (dataFlow == DataFlow.FREIGHT_COSTS_EXTERNAL_LINKED_DOCUMENTS_REQUEST) {
            integrationRequest = completeRequest(integrationRequest, systemReceiverLukoil);
            exportResult = exporter.export(integrationRequest,
                    configFactory.getFreightCostsExternalLinkedDocumentsRequestExportConfig(integrationRequest));
        } else if (dataFlow == DataFlow.INVENTORY_EXTERNAL_LINKED_DOCUMENTS_REQUEST) {
            integrationRequest = completeRequest(integrationRequest, systemReceiverLukoil);
            exportResult = exporter.export(integrationRequest,
                    configFactory.getInventoriesExternalLinkedDocumentsRequestExportConfig(integrationRequest));
        } else if (dataFlow == DataFlow.TRANSPORT_EVENT_DATES) {
            integrationRequest = completeRequest(integrationRequest, systemReceiverLukoil);
            exportResult = exporter.export(integrationRequest,
                    configFactory.getTransportEventDateExportConfig(integrationRequest));
        } else if (dataFlow == DataFlow.ACT_TRANSPORT_EVENT_DATES) {
            integrationRequest = completeRequest(integrationRequest, systemReceiverLukoil);
            exportResult = exporter.export(integrationRequest,
                    configFactory.getActTransportEventDateExportConfig(integrationRequest));
        } else {
            exportResult = ExportResult.builder(integrationRequest)
                    .addError("Export configuration for data flow not found!")
                    .build();
        }

        //TODO: refactor
        log.info("ExportResult.Status: {}, {}", exportResult.getStatus(), exportResult.getMessage());

        return exportResult;
    }

    //TODO: refactor systems' updates
    private IntegrationRequest completeRequest(IntegrationRequest integrationRequest, String... systemReceivers) {
        integrationRequest.setSystemSender(systemSender);
        integrationRequest.setSystemReceivers(systemReceivers);
        return integrationRequestService.save(integrationRequest);
    }

    private IntegrationRequestStatus.Status mapStatus(ExportResult.Status status) {
        if (status == null || status == ExportResult.Status.UNKNOWN) {
            return UNKNOWN;
        }
        if (status == ExportResult.Status.FAILURE) {
            return FAILED_TRANSFER;
        }
        if (status == ExportResult.Status.SUCCESS) {
            return SENT;
        }
        if (status == ExportResult.Status.SKIPPED) {
            return SKIPPED_TRANSFER;
        }
        log.warn("Return unknown ExportResult.Status: {}", status);
        return UNKNOWN;
    }
}
