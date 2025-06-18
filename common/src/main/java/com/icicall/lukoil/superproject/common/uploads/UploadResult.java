package com.icicall.lukoil.superproject.common.uploads;

import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Value
@AllArgsConstructor(access = AccessLevel.PACKAGE)
public class UploadResult<T> {
    T object;
    String source;
    UploadConfigurationDto uploadConfiguration;
    UploadStatus status;
    List<Message> messages;

    public String getMessagesText() {
        return messages.stream()
                .map(m -> m.getType() + ": " + m.getMessage())
                .collect(Collectors.joining(System.lineSeparator()));
    }

    public boolean hasErrors() {
        return has(messages, Type.ERROR, Type.SYS_ERROR);
    }

    private static boolean has(List<Message> messages, Type... types) {
        List<Type> typesFilter = List.of(types);
        return messages.stream()
                .anyMatch(m -> typesFilter.contains(m.getType()));
    }

    public boolean isSkipped() {
        return isSkipped(status);
    }

    private static boolean isSkipped(UploadStatus status) {
        return status == UploadStatus.SKIPPED;
    }

    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    @Value
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Message {
        Type type;
        Category category;
        String message;
        String field;
        String object;
        @EqualsAndHashCode.Exclude
        boolean tracked;

        private static Message info(String message) {
            return new Message(Type.INFO, Category.OTHER, message, null, null, false);
        }

        private static Message warning(String message) {
            return new Message(Type.WARNING, Category.OTHER, message, null, null, false);
        }

        private static Message error(String message, Category category, boolean tracked) {
            return error(category, null, null, message, tracked);
        }

        private static Message error(Category category, String field, String object, String message, boolean tracked) {
            return new Message(Type.ERROR, category, message, field, object, tracked);
        }

        private static Message sysError(String message, boolean tracked) {
            return new Message(Type.SYS_ERROR, Category.OTHER, message, null, null, tracked);
        }
    }

    public enum Type {
        INFO,
        WARNING,
        ERROR,
        SYS_ERROR
    }

    @Getter
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum Category {
        EXCEPTION_WHILE_PARSING,
        MISSING_PARSER,
        MISSING_ENTITY,
        MISSING_MAPPING,
        MISSING_REQUIRED_FIELDS,
        ENTITY_MISMATCH_STATE,
        OTHER
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Builder<T> {
        String source;
        UploadConfigurationDto uploadConfiguration;
        final List<Message> messages = new ArrayList<>();
        UploadStatus status;
        T object;

        public Builder<T> addUploadConfiguration(UploadConfigurationDto uploadConfiguration) {
            this.uploadConfiguration = uploadConfiguration;
            return this;
        }

        public Builder<T> addInfo(String msg) {
            if (!StringUtils.isBlank(msg)) {
                messages.add(Message.info(msg));
            }
            return this;
        }

        public Builder<T> addWarning(String msg) {
            return addWarning(msg, true);
        }

        public Builder<T> addWarning(String msg, boolean distinct) {
            if (!StringUtils.isBlank(msg)) {
                Message message = Message.warning(msg);
                if (!distinct || !messages.contains(message)) {
                    messages.add(Message.warning(msg));
                }
            }
            return this;
        }

        public Builder<T> addError(String msg) {
            if (!StringUtils.isBlank(msg)) {
                messages.add(Message.error(msg, Category.OTHER, true));
            }
            return this;
        }

        public Builder<T> addError(Category category, String msg) {
            if (category != null) {
                addError(category, msg, true);
            }
            return this;
        }

        public Builder<T> addError(Category category, String msg, boolean tracked) {
            if (category != null) {
                messages.add(Message.error(msg, category, tracked));
            }
            return this;
        }

        public Builder<T> addError(Category category, String field, String object, String msg) {
            if (category != null) {
                addError(category, field, object, msg, true);
            }
            return this;
        }

        public Builder<T> addError(Category category, String field, String object, String msg, boolean tracked) {
            if (category != null) {
                messages.add(Message.error(category, field, object, msg, tracked));
            }
            return this;
        }

        public Builder<T> addSysError(String msg) {
            if (!StringUtils.isBlank(msg)) {
                messages.add(Message.sysError(msg, true));
            }
            return this;
        }

        public Builder<T> addMessages(Collection<Message> messages) {
            Objects.requireNonNullElse(messages, Collections.<Message>emptyList())
                    .forEach(m -> {
                        if (!this.messages.contains(m)) {
                            this.messages.add(m);
                        }
                    });
            return this;
        }

        public Builder<T> skip() {
            this.status = UploadStatus.SKIPPED;
            return this;
        }

        public Builder<T> withSource(String source) {
            if (!StringUtils.isBlank(source)) {
                this.source = source;
            }
            return this;
        }

        public Builder<T> withStatus(UploadStatus status) {
            this.status = status;
            return this;
        }

        public Builder<T> withObject(T object) {
            this.object = object;
            return this;
        }

        public UploadResult<T> build() {
            return new UploadResult<>(object, source, uploadConfiguration, status, messages);
        }

        public boolean hasErrors() {
            return UploadResult.has(messages, Type.ERROR, Type.SYS_ERROR);
        }

        public boolean hasSysErrors() {
            return UploadResult.has(messages, Type.SYS_ERROR);
        }

        public boolean isSkipped() {
            return UploadResult.isSkipped(status);
        }
    }
}
