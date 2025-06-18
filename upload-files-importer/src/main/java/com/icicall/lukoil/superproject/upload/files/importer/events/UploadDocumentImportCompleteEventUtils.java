package com.icicall.lukoil.superproject.upload.files.importer.events;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.upload.files.importer.config.UploadDocumentImportProcessingConfig;
import com.icicall.lukoil.superproject.upload.files.importer.events.RouteTelegramSummaryImportCompleteEvent.RouteTelegramSummaryImportCompleteEventBuilder;
import com.icicall.lukoil.superproject.upload.files.importer.events.ShippingDocumentImportCompleteEvent.ShippingDocumentImportCompleteEventBuilder;
import com.icicall.lukoil.superproject.upload.files.importer.events.UploadDocumentImportCompleteEvent.UploadDocumentImportCompleteEventBuilder;
import lombok.experimental.UtilityClass;

@UtilityClass
public class UploadDocumentImportCompleteEventUtils {
    public ShippingDocumentImportCompleteEventBuilder<?, ?> getShippingDocumentImportCompleteEventBuilder(
            DataType dataType,
            UploadDocumentEventDto uploadDocumentEvent,
            UploadDocumentImportProcessingConfig importProcessingConfig) {
        ShippingDocumentImportCompleteEventBuilder<?, ?> importCompleteEventBuilder =
                ShippingDocumentImportCompleteEvent.builder();
        fillUploadDocumentImportCompleteEventBuilder(
                importCompleteEventBuilder, dataType, uploadDocumentEvent, importProcessingConfig);
        return importCompleteEventBuilder;
    }

    public RouteTelegramSummaryImportCompleteEventBuilder<?, ?> getRouteTelegramSummaryImportCompleteEventBuilder(
            DataType dataType,
            UploadDocumentEventDto uploadDocumentEvent,
            UploadDocumentImportProcessingConfig importProcessingConfig) {
        RouteTelegramSummaryImportCompleteEventBuilder<?, ?> importCompleteEventBuilder =
                RouteTelegramSummaryImportCompleteEvent.builder();
        fillUploadDocumentImportCompleteEventBuilder(
                importCompleteEventBuilder, dataType, uploadDocumentEvent, importProcessingConfig);
        return importCompleteEventBuilder;
    }

    private <T> void fillUploadDocumentImportCompleteEventBuilder(
            UploadDocumentImportCompleteEventBuilder<T, ?, ?> event,
            DataType dataType,
            UploadDocumentEventDto uploadDocumentEvent,
            UploadDocumentImportProcessingConfig importProcessingConfig) {
        event.dataType(dataType)
                .uploadDocumentEventId(uploadDocumentEvent.getId())
                .fileName(uploadDocumentEvent.getFileName())
                .uploadTimestamp(uploadDocumentEvent.getUploadTimestamp())
                .sendNotification(importProcessingConfig.isSendNotification())
                .checkSentNotification(importProcessingConfig.isCheckSentNotification())
                .sendIntegrationRequest(importProcessingConfig.isSendIntegrationRequest());
    }
}
