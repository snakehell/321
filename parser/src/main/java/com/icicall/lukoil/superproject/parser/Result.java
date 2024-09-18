package com.icicall.lukoil.superproject.parser;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static java.util.stream.Collectors.joining;

@Value
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public class Result<T> {
    UploadConfigurationDto uploadConfiguration;
    List<Message> messages;
    Collection<T> result;

    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    public List<Message> getMessages() {
        return Collections.unmodifiableList(messages);
    }

    public boolean hasErrors() {
        return hasErrors(messages);
    }

    private static boolean hasErrors(List<Message> messages) {
        return messages.stream().anyMatch(m -> m.getType() == Message.Type.ERROR);
    }

    @Override
    public String toString() {
        return "{\n"
                + "  messages=[\n"
                + "    " + messages.stream().map(Message::toString).collect(joining(",\n    ")) + "\n"
                + "  ],\n"
                + "  result=" + result + "\n"
                + "}";
    }

    @Value
    public static class Message {
        private static final String FATAL_ERROR_MARKER = "SysError";

        Type type;
        int index;
        String marker;
        String objectCode;
        String message;

        private Message(Type type, int index, String objectCode, String marker, String message) {
            this.type = type;
            this.index = index;
            this.objectCode = objectCode;
            this.marker = marker;
            this.message = message;
        }

        private static Message createInfo(int index, Scope scope, String message) {
            return new Message(Type.INFO, index, scope.getObjectCode(), scope.getFieldName(), message);
        }

        private static Message createWarning(int index, Scope scope, String message) {
            return new Message(Type.WARNING, index, scope.getObjectCode(), scope.getFieldName(), message);
        }

        private static Message createValidationError(int index, Scope scope, String message) {
            return new Message(Type.ERROR, index, scope.getObjectCode(), scope.getFieldName(), message);
        }

        private static Message createSystemError(int index, String message) {
            return new Message(Type.ERROR, index, null, FATAL_ERROR_MARKER, message);
        }

        public enum Type {
            INFO,
            WARNING,
            ERROR
        }

        public static class Scope {
            private final String objectCode;
            private final String fieldName;

            public static final Scope GLOBAL = new Scope(null, null);

            public Scope(String objectCode, String fieldName) {
                this.objectCode = objectCode;
                this.fieldName = fieldName;
            }

            public static Scope object(String objectCode) {
                return new Scope(objectCode, null);
            }

            public Scope getChild(String childField) {
                return new Scope(objectCode, ((fieldName != null) ? fieldName + "." : "") + childField);
            }

            public String getObjectCode() {
                return objectCode;
            }

            public String getFieldName() {
                return fieldName;
            }
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Builder<T> {
        final List<Message> messages = new ArrayList<>();
        final List<T> result = new ArrayList<>();
        UploadConfigurationDto uploadConfiguration;

        public Builder<T> addMessage(Message msg) {
            Message message = new Message(msg.type, getNextMessageIndex(), msg.objectCode, msg.marker, msg.message);
            messages.add(message);
            return this;
        }

        public Builder<T> addInfo(Message.Scope scope, String message) {
            Message msg = Message.createInfo(getNextMessageIndex(), scope, message);
            messages.add(msg);
            return this;
        }

        public Builder<T> addInfo(String message) {
            return addInfo(Message.Scope.GLOBAL, message);
        }

        public Builder<T> addWarning(Message.Scope scope, String message) {
            messages.add(Message.createWarning(getNextMessageIndex(), scope, message));
            return this;
        }

        public Builder<T> addWarning(String message) {
            return addWarning(Message.Scope.GLOBAL, message);
        }

        public Builder<T> addValidationError(Message.Scope scope, String message) {
            Message msg = Message.createValidationError(getNextMessageIndex(), scope, message);
            messages.add(msg);
            return this;
        }

        public Builder<T> addValidationError(String fieldName, String message) {
            return addValidationError(new Message.Scope(null, fieldName), message);
        }

        public Builder<T> addSystemError(String message) {
            Message msg = Message.createSystemError(getNextMessageIndex(), message);
            messages.add(msg);
            return this;
        }

        private int getNextMessageIndex() {
            return messages.size() + 1;
        }

        public Builder<T> addUploadConfiguration(UploadConfigurationDto uploadConfiguration) {
            this.uploadConfiguration = uploadConfiguration;
            return this;
        }

        public Builder<T> add(T result) {
            this.result.add(result);
            return this;
        }

        public Result<T> build() {
            return new Result<>(uploadConfiguration, messages, result);
        }
    }
}
