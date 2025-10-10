package com.icicall.lukoil.superproject.web.cargomovement.validation;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.List;

import static java.util.Collections.emptyList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class TransshipmentActValidatorMessage {
    //Поле используется в компоненте Менеджера для указания номера документа в сообщении.
    @Setter
    String outerTransshipmentActNumber;

    final TransshipmentActValidationMessageDetails detailedMessage;

    final boolean error;

    public static TransshipmentActValidatorMessage buildErrorMessage(String message) {
        return buildErrorMessage(message, emptyList());
    }

    public static TransshipmentActValidatorMessage buildErrorMessage(String message, String param) {
        return buildErrorMessage(message, List.of(param));
    }

    public static TransshipmentActValidatorMessage buildErrorMessage(String message, List<String> params) {
        return new TransshipmentActValidatorMessage(
                new TransshipmentActValidationMessageDetails(message, params), true);
    }

    public static TransshipmentActValidatorMessage buildInfoMessage(String message) {
        return buildInfoMessage(message, emptyList());
    }

    public static TransshipmentActValidatorMessage buildInfoMessage(String message, String param) {
        return buildInfoMessage(message, List.of(param));
    }

    public static TransshipmentActValidatorMessage buildInfoMessage(String message, List<String> params) {
        return new TransshipmentActValidatorMessage(
                new TransshipmentActValidationMessageDetails(message, params), false);
    }

    public static TransshipmentActValidatorMessage buildMessageByStatus(String message, boolean error) {
        return error
                ? buildErrorMessage(message)
                : buildInfoMessage(message);
    }

    public static TransshipmentActValidatorMessage empty() {
        return new TransshipmentActValidatorMessage(null, false);
    }

    public boolean isEmpty() {
        return detailedMessage == null;
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    public static class TransshipmentActValidationMessageDetails {
        String message;
        List<String> messageParams;
    }
}
