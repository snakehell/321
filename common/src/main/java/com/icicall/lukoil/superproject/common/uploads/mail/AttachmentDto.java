package com.icicall.lukoil.superproject.common.uploads.mail;

import lombok.Builder;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.NonFinal;

import java.util.UUID;

@Builder
@Value
public class AttachmentDto {
    UUID id;
    String fileName;
    String contentType;
    Integer size;

    //TODO: refactor
    @NonFinal
    @Setter
    UUID uploadDocumentHeaderId;
    @NonFinal
    @Setter
    byte[] content;
}
