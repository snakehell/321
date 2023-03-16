package com.icicall.lukoil.superproject.integration.common;

import lombok.Builder;
import lombok.Value;

import javax.validation.constraints.NotNull;
import java.util.Collection;

@Value
@Builder
public class DocumentStatus {
    @NotNull
    String documentId;
    @NotNull
    Integer status;
    String number;
    Collection<Message> messages;

    @Value
    public static class Message {
        String index;
        String messageType;
        String description;
    }
}
