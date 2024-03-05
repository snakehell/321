package com.icicall.lukoil.superproject.common.uploads;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.StringJoiner;
import java.util.UUID;

/**
 * События загрузки файлов.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UploadDocumentEventDto {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    UUID id;
    String fileName;
    String contentType;
    Long size;
    String description;
    DataType dataType;
    UploadDocumentEventStatus status;
    UploadDocumentEventSource source;
    String uploadUsername;
    LocalDateTime uploadTimestamp;
    String processedUsername;
    LocalDateTime processedTimestamp;
    UUID uploadDocumentHeaderId;
    boolean suspended = false;

    public String getUploadedInfo() {
        return buildInfo(uploadUsername, uploadTimestamp);
    }

    public String getProcessedInfo() {
        return buildInfo(processedUsername, processedTimestamp);
    }

    private String buildInfo(String username, LocalDateTime timestamp) {
        StringJoiner joiner = new StringJoiner(System.lineSeparator());

        if (username != null && !username.isBlank()) {
            joiner.add(username);
        }
        if (timestamp != null) {
            joiner.add(timestamp.format(DATE_TIME_FORMATTER));
        }

        return joiner.toString();
    }

    //TODO: get rid specific dataType check
    public boolean isReimportAvailable() {
        return status == UploadDocumentEventStatus.PROCESSING_ERROR
                && !suspended
                && dataType != DataType.TRANSSHIPMENT_ACT_UPLOADS;
    }
}
