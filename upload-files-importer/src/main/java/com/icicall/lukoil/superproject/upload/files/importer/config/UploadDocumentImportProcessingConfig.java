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

    public static UploadDocumentImportProcessingConfig importQuietly() {
        return new UploadDocumentImportProcessingConfig(false, false, false);
    }

    public static UploadDocumentImportProcessingConfig importReport(boolean sendIntegrationRequest) {
        return new UploadDocumentImportProcessingConfig(true, true, sendIntegrationRequest);
    }

    public static UploadDocumentImportProcessingConfig build(boolean sendNotification) {
        return new UploadDocumentImportProcessingConfig(sendNotification, false, false);
    }
}
