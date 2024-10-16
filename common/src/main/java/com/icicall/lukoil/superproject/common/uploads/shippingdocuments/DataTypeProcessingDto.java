package com.icicall.lukoil.superproject.common.uploads.shippingdocuments;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventSource;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.UUID;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DataTypeProcessingDto {
    DataType dataType;
    Instant processedTimestamp;
    Integer contentHash;
    Integer additionalContentHash;
    boolean processed;
    UUID uploadDocumentEventId;
    UploadDocumentEventSource source;
}
