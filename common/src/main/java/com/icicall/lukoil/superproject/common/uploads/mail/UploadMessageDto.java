package com.icicall.lukoil.superproject.common.uploads.mail;

import lombok.Builder;
import lombok.Singular;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.Collection;

@Builder
@Value
public class UploadMessageDto {
    String messageId;
    String from;
    LocalDateTime sentDate;
    LocalDateTime receivedDate;
    LocalDateTime uploadTimestamp;
    String subject;
    String contentType;
    Integer size;
    Status status;

    @Singular
    Collection<AttachmentDto> attachments;

    public enum Status {
        SUCCESS,
        FAILURE
    }
}
