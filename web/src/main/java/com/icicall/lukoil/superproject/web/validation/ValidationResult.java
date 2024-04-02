package com.icicall.lukoil.superproject.web.validation;

import com.icicall.lukoil.superproject.application.common.Result;
import lombok.experimental.SuperBuilder;

@SuperBuilder
public final class ValidationResult extends Result {
    public static ValidationResult buildSuccessValidationResult() {
        return ValidationResult.builder()
                .status(Status.SUCCESS)
                .build();
    }

    public static ValidationResult buildFailureValidationResult(String message) {
        return ValidationResult.builder()
                .status(Status.FAILURE)
                .message(message)
                .build();
    }
}
