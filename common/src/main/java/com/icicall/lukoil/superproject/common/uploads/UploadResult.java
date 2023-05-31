package com.icicall.lukoil.superproject.common.uploads;

import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@Value
public class UploadResult<T> {
    T objectId;
    UploadDocumentEventStatus status;
    List<Message> messages;

    public String getMessagesText() {
        return messages.stream()
                .map(m -> m.getType() + ": " + m.getMessage())
                .collect(Collectors.joining(System.lineSeparator()));
    }

    public boolean hasErrors() {
        return hasErrors(messages);
    }

    private static boolean hasErrors(List<Message> messages) {
        return messages.stream().anyMatch(m -> m.getType() == Type.ERROR);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static <T> CollectionBuilder<T> collectionBuilder() {
        return new CollectionBuilder<>();
    }

    @Value
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Message {
        Type type;
        String message;

        static Message info(String message) {
            return new Message(Type.INFO, message);
        }

        static Message warning(String message) {
            return new Message(Type.WARNING, message);
        }

        static Message error(String message) {
            return new Message(Type.ERROR, message);
        }
    }

    public enum Type {
        INFO,
        WARNING,
        ERROR
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Builder {
        final List<Message> messages = new ArrayList<>();
        UploadDocumentEventStatus status;

        public Builder addInfo(String msg) {
            if (!StringUtils.isBlank(msg)) {
                messages.add(Message.info(msg));
            }
            return this;
        }

        public Builder addWarning(String msg) {
            if (!StringUtils.isBlank(msg)) {
                messages.add(Message.warning(msg));
            }
            return this;
        }

        public Builder addError(String msg) {
            if (!StringUtils.isBlank(msg)) {
                messages.add(Message.error(msg));
            }
            return this;
        }

        public boolean hasErrors() {
            return UploadResult.hasErrors(messages);
        }

        public Builder withStatus(UploadDocumentEventStatus status) {
            this.status = status;
            return this;
        }

        public <T> UploadResult<T> build() {
            return new UploadResult<>(null, status, messages);
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class CollectionBuilder<T> {
        final HashMap<T, ResultHolder> results = new HashMap<>();

        private ResultHolder find(T id) {
            return results.computeIfAbsent(id, (k) -> new ResultHolder());
        }

        public CollectionBuilder<T> addInfo(String msg, T id) {
            if (!StringUtils.isBlank(msg)) {
                find(id).getMessages().add(Message.info(msg));
            }
            return this;
        }

        public CollectionBuilder<T> addWarning(String msg, T id) {
            if (!StringUtils.isBlank(msg)) {
                find(id).getMessages().add(Message.warning(msg));
            }
            return this;
        }

        public CollectionBuilder<T> addError(String msg, T id) {
            if (!StringUtils.isBlank(msg)) {
                find(id).getMessages().add(Message.error(msg));
            }
            return this;
        }

        public boolean hasErrors(T id) {
            ResultHolder resultHolder = results.get(id);
            return resultHolder != null && resultHolder.hasErrors();
        }

        public boolean hasErrors() {
            return results.values()
                    .stream()
                    .anyMatch(ResultHolder::hasErrors);
        }

        public CollectionBuilder<T> withStatus(UploadDocumentEventStatus status, T id) {
            find(id).status = status;
            return this;
        }

        public Collection<UploadResult<T>> build() {
            return results.entrySet()
                    .stream()
                    .map(e -> {
                        ResultHolder resultHolder = e.getValue();
                        return new UploadResult<>(e.getKey(),
                                resultHolder.getStatus(),
                                resultHolder.getMessages());
                    })
                    .collect(Collectors.toList());
        }

        @NoArgsConstructor(access = AccessLevel.PRIVATE)
        @FieldDefaults(level = AccessLevel.PRIVATE)
        @Getter
        private static class ResultHolder {
            final List<Message> messages = new ArrayList<>();
            UploadDocumentEventStatus status;

            boolean hasErrors() {
                return UploadResult.hasErrors(messages);
            }
        }
    }
}
