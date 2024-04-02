package com.icicall.lukoil.superproject.application.common;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class RequestResult<T> extends Result {
    T entity;

    public static <T> RequestResult<T> buildSuccessRequestResult() {
        return RequestResult.<T>builder()
                .status(Status.SUCCESS)
                .build();
    }

    public static <T> RequestResult<T> buildSuccessRequestResult(T entity) {
        return RequestResult.<T>builder()
                .status(Status.SUCCESS)
                .entity(entity)
                .build();
    }

    public static <T> RequestResult<T> buildSuccessRequestResult(T entity, String message) {
        return RequestResult.<T>builder()
                .status(Status.SUCCESS)
                .entity(entity)
                .message(message)
                .build();
    }

    public static <T> RequestResult<T> buildFailureRequestResult(String message) {
        return RequestResult.<T>builder()
                .status(Status.FAILURE)
                .message(message)
                .build();
    }

    public static <T> RequestResult<T> buildFailureRequestResult(T entity, String message) {
        return RequestResult.<T>builder()
                .status(Status.FAILURE)
                .entity(entity)
                .message(message)
                .build();
    }
}

