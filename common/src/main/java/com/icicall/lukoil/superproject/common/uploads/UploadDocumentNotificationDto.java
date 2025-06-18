package com.icicall.lukoil.superproject.common.uploads;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Уведомления по результатам загрузки файлов.
 */
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UploadDocumentNotificationDto<T> {
    UUID uploadDocumentEventId;
    LocalDateTime timestamp;
    String notifyType;
    @Builder.Default
    boolean skipped = false;

    T details;
}
