package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActPlacementResult {
    List<Message> messages;

    public List<String> getInfo() {
        return messages.stream()
                .filter(Message::isInfo)
                .map(Message::getValue)
                .collect(Collectors.toList());
    }

    public List<String> getErrors() {
        return messages.stream()
                .filter(Message::isError)
                .map(Message::getValue)
                .collect(Collectors.toList());
    }

    public static Builder builder() {
        return new Builder();
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Builder {
        final List<Message> messages = new ArrayList<>();

        public Builder addInfo(String msg) {
            if (!StringUtils.isBlank(msg)) {
                messages.add(Message.info(msg));
            }
            return this;
        }

        public Builder addError(String msg) {
            if (!StringUtils.isBlank(msg)) {
                messages.add(Message.error(msg));
            }
            return this;
        }

        public TransshipmentActPlacementResult build() {
            return new TransshipmentActPlacementResult(messages);
        }
    }

    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    private static class Message {
        Type type;
        @Getter(AccessLevel.PRIVATE)
        String value;

        private static Message info(String message) {
            return new Message(Type.INFO, message);
        }

        private static Message error(String message) {
            return new Message(Type.ERROR, message);
        }

        public boolean isError() {
            return type == Type.ERROR;
        }

        public boolean isInfo() {
            return type == Type.INFO;
        }
    }

    private enum Type {
        INFO,
        ERROR
    }
}

