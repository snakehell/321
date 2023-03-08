package com.icicall.lukoil.superproject.common.uploaddocuments;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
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
    UploadDocumentState state;
}
