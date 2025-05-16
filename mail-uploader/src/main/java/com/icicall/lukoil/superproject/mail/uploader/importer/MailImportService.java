package com.icicall.lukoil.superproject.mail.uploader.importer;

import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.upload.files.importer.UploadDocumentImporter;
import com.icicall.lukoil.superproject.upload.files.importer.config.UploadDocumentImportProcessingConfig;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MailImportService {
    UploadDocumentImporter importer;

    @Async("mailImporterExecutor")
    public void processImport(UploadDocumentEventDto uploadDocumentEvent,
                              UploadDocumentImportProcessingConfig importProcessingConfig) {
        importer.reimportData(uploadDocumentEvent, importProcessingConfig);
    }
}
