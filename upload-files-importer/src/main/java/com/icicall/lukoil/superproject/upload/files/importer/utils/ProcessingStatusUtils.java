package com.icicall.lukoil.superproject.upload.files.importer.utils;

import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import lombok.experimental.UtilityClass;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.Collection;

import static com.icicall.lukoil.superproject.common.uploads.UploadStatus.PROCESSING_ERROR;
import static com.icicall.lukoil.superproject.common.uploads.UploadStatus.SYS_ERROR;

@UtilityClass
public class ProcessingStatusUtils {
    public <T extends UploadDocumentContentDto> void fillProcessingStatus(Collection<T> data,
                                                                          UploadResult<?> uploadResult) {
        UploadDocumentContentDto.Status status = resolveProcessingStatus(uploadResult);
        LocalDateTime processedTimestamp = LocalDateTime.now();
        String description = uploadResult.getMessagesText();

        data.forEach(d -> fillProcessingStatus(d, status, processedTimestamp, description));
    }

    public <T extends UploadDocumentContentDto> void fillProcessingStatus(Collection<T> data,
                                                                          UploadDocumentContentDto.Status status,
                                                                          String description) {
        LocalDateTime processedTimestamp = LocalDateTime.now();

        if (!CollectionUtils.isEmpty(data)) {
            data.forEach(d -> fillProcessingStatus(d, status, processedTimestamp, description));
        }
    }

    public <T extends UploadDocumentContentDto> void fillProcessingStatus(T data, UploadResult<?> uploadResult) {
        fillProcessingStatus(data,
                resolveProcessingStatus(uploadResult),
                LocalDateTime.now(),
                uploadResult.getMessagesText());
    }

    private <T extends UploadDocumentContentDto> void fillProcessingStatus(T data,
                                                                           UploadDocumentContentDto.Status status,
                                                                           LocalDateTime processedTimestamp,
                                                                           String description) {
        data.setProcessingStatus(status);
        data.setProcessingTimestamp(processedTimestamp);
        data.setProcessingDescription(description);
    }

    private UploadDocumentContentDto.Status resolveProcessingStatus(UploadResult<?> uploadResult) {
        return uploadResult.getStatus() == PROCESSING_ERROR || uploadResult.getStatus() == SYS_ERROR
                ? UploadDocumentContentDto.Status.FAILED
                : UploadDocumentContentDto.Status.PROCESSED;
    }
}
