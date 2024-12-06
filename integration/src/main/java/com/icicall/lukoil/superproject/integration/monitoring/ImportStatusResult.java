package com.icicall.lukoil.superproject.integration.monitoring;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Value;

@Value
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ImportStatusResult {

    StatusType status;
    String message;

    public static ImportStatusResult buildSuccess() {
        return new ImportStatusResult(StatusType.SUCCESS, null);
    }

    public static ImportStatusResult buildFailure(String message) {
        return new ImportStatusResult(StatusType.FAILURE, message);
    }

    public boolean isSuccess() {
        return getStatus() == StatusType.SUCCESS;
    }

    private enum StatusType {
        SUCCESS,
        FAILURE
    }
}
