package com.icicall.lukoil.superproject.common.uploads.transshipmentacts;

import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * События загрузки файлов по актам перевалки.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransshipmentActUploadEventDto {
    UUID id;
    String fileName;
    String uploadConfiguration;
    String uploadUsername;
    LocalDateTime processedTimestamp;
    LocalDateTime uploadTimestamp;
    UploadStatus parsingStatus;
    UploadStatus processingStatus;
    UploadStatus savingStatus;

    UUID uploadDocumentHeaderId;
}
