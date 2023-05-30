package com.icicall.lukoil.superproject.integration.requests;

import com.fasterxml.jackson.core.type.TypeReference;
import com.icicall.ideal.jobs.api.JobProcessor;
import com.icicall.lukoil.superproject.common.integration.JobTypes;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ResourceBundle;
import java.util.UUID;

import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.INTEGRATION_REQUEST_FAILED_TRANSFER;
import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.INTEGRATION_REQUEST_SENT;
import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.INTEGRATION_REQUEST_SKIPPED_TRANSFER;
import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.INTEGRATION_REQUEST_UNKNOWN_TRANSFER_STATUS;
import static java.text.MessageFormat.format;

/**
 * Обработчик задач по передаче справочника танкеров.
 */
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IntegrationRequestJobProcessor implements JobProcessor<UUID> {
    IntegrationRequestExporter exporter;
    ResourceBundle messagesBundle;

    @Override
    public String getProcessingJobsType() {
        return JobTypes.INTEGRATION_REQUEST;
    }

    @SneakyThrows
    @Override
    public String processJobBody(UUID integrationRequestId) {
        ExportResult<IntegrationRequest> exportResult = exporter.export(integrationRequestId);
        if (exportResult.getStatus() == ExportResult.Status.SUCCESS) {
            return format(messagesBundle.getString(INTEGRATION_REQUEST_SENT), integrationRequestId);
        } else if (exportResult.getStatus() == ExportResult.Status.FAILURE) {
            return format(messagesBundle.getString(INTEGRATION_REQUEST_FAILED_TRANSFER),
                    integrationRequestId,
                    exportResult.getMessage());
        } else if (exportResult.getStatus() == ExportResult.Status.SKIPPED) {
            return format(messagesBundle.getString(INTEGRATION_REQUEST_SKIPPED_TRANSFER), integrationRequestId);
        } else {
            return format(messagesBundle.getString(INTEGRATION_REQUEST_UNKNOWN_TRANSFER_STATUS), integrationRequestId);
        }
    }

    @Override
    public TypeReference<UUID> getJobBodyTypeReference() {
        return new TypeReference<>() {};
    }
}
