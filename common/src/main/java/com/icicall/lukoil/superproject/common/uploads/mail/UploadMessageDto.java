package com.icicall.lukoil.superproject.common.uploads.mail;

import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.Singular;

import java.time.LocalDateTime;
import java.util.Collection;

@Builder
@Getter
@EqualsAndHashCode
public class UploadMessageDto {
    String messageId;
    String from;
    String host;
    LocalDateTime sentDate;
    LocalDateTime receivedDate;
    LocalDateTime uploadTimestamp;
    String subject;
    String contentType;
    Integer size;
    String senderCompanyCode;
    @Setter
    Status status;

    @Singular
    Collection<AttachmentDto> attachments;

    public enum Status {
        SUCCESS,
        FAILURE
    }
}
