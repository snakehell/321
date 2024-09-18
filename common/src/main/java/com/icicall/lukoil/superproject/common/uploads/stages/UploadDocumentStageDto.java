package com.icicall.lukoil.superproject.common.uploads.stages;

import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

/**
 * События загрузки файлов.
 */
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UploadDocumentStageDto<T> {
    UploadDocumentStageType type;
    UploadStatus status;
    LocalDateTime startTimestamp;
    LocalDateTime endTimestamp;
    String description;

    T details;
}
