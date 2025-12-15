package com.icicall.lukoil.superproject.web.cargomovement.validation;

import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.util.CollectionUtils;

import java.text.MessageFormat;
import java.util.List;
import java.util.ResourceBundle;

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

    @FieldDefaults(level = AccessLevel.PRIVATE)
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    public static class TransshipmentActValidationMessageDetails {
        String message;
        List<String> messageParams;

        public String getFormattedMessage(ResourceBundle messagesBundle) {
            if (StringUtils.isBlank(message)) {
                return "";
            }

            return !CollectionUtils.isEmpty(messageParams)
                    ? MessageFormat.format(messagesBundle.getString(message), messageParams.toArray())
                    : messagesBundle.getString(message);
        }
    }
}
