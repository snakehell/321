package com.icicall.lukoil.superproject.application.common;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Singular;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Getter
@SuperBuilder(builderMethodName = "_builder")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class Result {
    Status status;
    @Singular
    List<String> messages;

    public boolean isSuccess() {
        return status == Status.SUCCESS;
    }

    public boolean isWarning() {
        return status == Status.WARNING;
    }

    public boolean isFailure() {
        return status == Status.FAILURE;
    }

    protected enum Status {
        SUCCESS,
        WARNING,
        FAILURE
    }
}
