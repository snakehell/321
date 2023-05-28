package com.icicall.lukoil.superproject.integration.exporter;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ExportResult<T> {

    private Status status;
    private T exportObject;
    private String message;
    private String externalCode;

    public String getTruncatedMessage(int length) {
        return message != null && message.length() > length
                ? message.substring(0, length)
                : message;
    }

    public boolean hasErrors() {
        return status == Status.FAILURE;
    }

    public boolean isExportSkipped() {
        return status == Status.SKIPPED;
    }

    public static <T> Builder<T> builder(@NonNull T id) {
        return new Builder<>(id);
    }

    public enum Status {
        SUCCESS,
        FAILURE,
        SKIPPED,
        UNKNOWN
    }

    @RequiredArgsConstructor
    public static class Builder<T> {

        private final List<String> messages = new ArrayList<>();
        private final T exportObject;
        private Status status = Status.UNKNOWN;
        @Setter
        private String externalCode;

        public Builder<T> addMessage(@NonNull String message) {
            messages.add(message);

            return this;
        }

        public Builder<T> addError(String message) {
            if (StringUtils.isNotEmpty(message)) {
                messages.add(message);
            }

            status = Status.FAILURE;

            return this;
        }

        public Builder<T> addError(String message, Exception exception) {
            String exceptionMessage = String.join("\n", ExceptionUtils.getRootCauseStackTrace(exception));

            String resultMessage = String.format("%s\nException: %s\n",
                    message,
                    exceptionMessage.substring(0, Integer.min(exceptionMessage.length(), 2000)));

            return addError(resultMessage);
        }

        public Builder<T> skipExport(String message) {
            if (StringUtils.isNotEmpty(message)) {
                messages.add(message);
            }

            status = Status.SKIPPED;

            return this;
        }

        public ExportResult<T> build() {
            String message = String.join("\n", messages);

            return new ExportResult<>(status, exportObject, message, externalCode);
        }

        public boolean hasErrors() {
            return status == Status.FAILURE;
        }

        public boolean isExportSkipped() {
            return status == Status.SKIPPED;
        }

        ExportResult<T> buildSuccess() {
            status = Status.SUCCESS;

            return build();
        }
    }
}
