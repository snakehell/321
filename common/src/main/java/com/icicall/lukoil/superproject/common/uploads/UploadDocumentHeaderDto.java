package com.icicall.lukoil.superproject.common.uploads;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UploadDocumentHeaderDto implements Serializable {
    UUID id;
    UUID entityId;
    String fileName;
    String contentType;
    String description;
    UploadDocumentState state;
    DataType dataType;
    String username;
    Instant creationDate;

    public LocalDateTime getCreationDate() {
        if (creationDate == null) {
            return null;
        }
        return LocalDateTime.ofInstant(creationDate, ZoneId.systemDefault());
    }
}
