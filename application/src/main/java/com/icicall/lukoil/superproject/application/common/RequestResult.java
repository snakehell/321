package com.icicall.lukoil.superproject.application.common;

import lombok.Builder;
import lombok.Singular;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class RequestResult<T> {
    Status status;
    @Singular
    List<String> messages;
    T entity;

    public boolean isSuccess() {
        return status == Status.SUCCESS;
    }

    public boolean isFailure() {
        return status == Status.FAILURE;
    }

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

    private enum Status {
        SUCCESS,
        FAILURE
    }
}

