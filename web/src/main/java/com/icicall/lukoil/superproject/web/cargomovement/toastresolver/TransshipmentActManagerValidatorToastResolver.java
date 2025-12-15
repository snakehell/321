package com.icicall.lukoil.superproject.web.cargomovement.toastresolver;

import com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorMessage;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.NonNull;

import java.text.MessageFormat;
import java.util.Optional;
import java.util.ResourceBundle;

public final class TransshipmentActManagerValidatorToastResolver extends TransshipmentActValidatorToastResolver {
    public TransshipmentActManagerValidatorToastResolver(ResourceBundle messagesBundle) {
        super(messagesBundle);
    }

    @Override
    public void show(@NonNull TransshipmentActValidatorMessage validationMessage) {
        if (!validationMessage.isError()) {
            ToastAssistant.showInfo(formatMessage("validationInfoInDocumentWithMessage",
                    validationMessage));
            return;
        }

        ToastAssistant.showError(formatMessage("validationErrorInDocumentWithErrorMessage",
                validationMessage));
    }

    private String formatMessage(String messageFormat, @NonNull TransshipmentActValidatorMessage validationMessage) {
        String message = Optional.ofNullable(validationMessage.getDetailedMessage())
                .map(dm -> dm.getFormattedMessage(messagesBundle))
                .orElseThrow(() -> new IllegalStateException("Detailed message is missing"));

        return getFormattedResultMessage(
                messagesBundle.getString(messageFormat),
                validationMessage.getOuterTransshipmentActNumber(),
                message);
    }

    private String getFormattedResultMessage(String template,
                                             String actNumber,
                                             String errorMessage) {
        return MessageFormat.format(template, actNumber, errorMessage);
    }
}
