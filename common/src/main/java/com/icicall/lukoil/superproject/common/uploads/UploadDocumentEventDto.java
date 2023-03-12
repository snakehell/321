package com.icicall.lukoil.superproject.common.uploads;

import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;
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
    UUID id;
    String fileName;
    String contentType;
    Long size;
    String description;
    DataType dataType;
    UploadDocumentEventStatus status;
    String uploadUsername;
    LocalDateTime uploadTimestamp;
    String processedUsername;
    LocalDateTime processedTimestamp;
    UUID uploadDocumentHeaderId;

    List<? extends UploadDocumentContentDto> positions;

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
            joiner.add(timestamp.toString());
        }

        return joiner.toString();
    }
}
