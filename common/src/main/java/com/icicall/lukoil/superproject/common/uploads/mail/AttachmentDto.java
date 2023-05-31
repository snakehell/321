package com.icicall.lukoil.superproject.common.uploads.mail;

import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Builder
@Value
public class AttachmentDto {
    String fileName;
    String contentType;
    Integer size;
    UUID uploadDocumentHeaderId;

    byte[] content;
}
