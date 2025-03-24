package com.icicall.lukoil.superproject.common.utils;

import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RequestStatus {
    Status status;
    List<Message> messages;

    protected RequestStatus(RequestStatusBuilder builder) {
        this.status = builder.getStatus();
        this.messages = builder.getMessages();
    }

    public boolean isSuccess() {
        return status == Status.SUCCESS;
    }

    public boolean isFailure() {
        return status == Status.FAILURE;
    }

    public boolean hasMessages() {
        return messages != null && !messages.isEmpty();
    }

    public String getMessage() {
        return getMessage(null, System.lineSeparator());
    }

    public String getMessage(ResourceBundle bundle) {
        return getMessage(bundle, System.lineSeparator());
    }

    public String getMessage(ResourceBundle bundle, String delimiter) {
        if (hasMessages()) {
            return messages.stream()
                    .map(m -> m.build(bundle))
                    .collect(Collectors.joining(delimiter));
        }
        return null;
    }

    public static RequestStatusBuilder builder() {
        return new RequestStatusBuilder() {};
    }

    @Getter(AccessLevel.PROTECTED)
    public abstract static class RequestStatusBuilder {
        private Status status;
        private final List<Message> messages = new ArrayList<>();

        public RequestStatusBuilder withMessage(String bundleKey) {
            if (!StringUtils.isBlank(bundleKey)) {
                messages.add(new Message(bundleKey));
            }
            return this;
        }

        public RequestStatusBuilder withMessage(String bundleKey, List<String> params) {
            if (!StringUtils.isBlank(bundleKey)) {
                messages.add(new Message(bundleKey, params));
            }
            return this;
        }

        public RequestStatusBuilder success() {
            status = Status.SUCCESS;
            return this;
        }

        public RequestStatusBuilder failure() {
            status = Status.FAILURE;
            return this;
        }

        public RequestStatus build() {
            return new RequestStatus(this);
        }

        public RequestStatus buildSuccess() {
            return success()
                    .build();
        }

        public RequestStatus buildFailure(String bundleKey) {
            return withMessage(bundleKey)
                    .failure()
                    .build();
        }
    }

    private enum Status {
        SUCCESS,
        FAILURE
    }

    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    private static class Message {
        String bundleKey;
        List<String> params;

        private Message(String bundleKey) {
            this(bundleKey, null);
        }

        protected String build(ResourceBundle bundle) {
            if (bundle == null) {
                return bundleKey;
            }
            return params == null || params.isEmpty()
                    ? bundle.getString(bundleKey)
                    : MessageFormat.format(bundle.getString(bundleKey), params.toArray());
        }
    }
}
