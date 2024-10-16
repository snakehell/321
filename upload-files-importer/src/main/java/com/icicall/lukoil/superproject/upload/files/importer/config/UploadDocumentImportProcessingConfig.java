package com.icicall.lukoil.superproject.upload.files.importer.config;

import lombok.Value;

@Value
public class UploadDocumentImportProcessingConfig {
    boolean sendNotification;
    boolean checkSentNotification;
    boolean sendIntegrationRequest;

    public static UploadDocumentImportProcessingConfig importQuietly() {
        return new UploadDocumentImportProcessingConfig(false, false, false);
    }

    public static UploadDocumentImportProcessingConfig importReport() {
        return new UploadDocumentImportProcessingConfig(true, true, true);
    }

    public static UploadDocumentImportProcessingConfig build(boolean sendNotification) {
        return new UploadDocumentImportProcessingConfig(sendNotification, false, false);
    }
}
