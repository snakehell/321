package com.icicall.lukoil.superproject.common.uploads;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Singular;
import lombok.Value;

import java.util.List;

@Data
@Builder
public class UploadResult {
    UploadDocumentEventStatus status;
    @Singular
    List<Message> parsingMessages;
    @Singular
    List<Message> processingMessages;

    @Value
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Message {
        Type type;
        String message;

        public static Message info(String message) {
            return new Message(Type.INFO, message);
        }

        public static Message warning(String message) {
            return new Message(Type.WARNING, message);
        }

        public static Message error(String message) {
            return new Message(Type.ERROR, message);
        }
    }

    public enum Type {
        INFO,
        WARNING,
        ERROR
    }
}
