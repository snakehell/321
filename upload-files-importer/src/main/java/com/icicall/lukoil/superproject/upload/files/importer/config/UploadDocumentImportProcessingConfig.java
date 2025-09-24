package com.icicall.lukoil.superproject.upload.files.importer.config;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Value;

@Value
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class UploadDocumentImportProcessingConfig {
    boolean sendNotification;
    boolean checkSentNotification;
    boolean sendIntegrationRequest;
    boolean deletedEntity;

    public static UploadDocumentImportProcessingConfig importQuietly() {
        return new UploadDocumentImportProcessingConfig(false, false, false, false);
    }

    public static UploadDocumentImportProcessingConfig importReport(boolean sendIntegrationRequest) {
        return new UploadDocumentImportProcessingConfig(true, true, sendIntegrationRequest, false);
    }

    public static UploadDocumentImportProcessingConfig build(boolean sendNotification, boolean deletedEntity) {
        return new UploadDocumentImportProcessingConfig(sendNotification, false, false, deletedEntity);
    }
}
