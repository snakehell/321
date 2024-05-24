package com.icicall.lukoil.superproject.web.cargomovement.toastresolver;

import com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorMessage;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.NonNull;
import org.springframework.util.CollectionUtils;

import java.text.MessageFormat;
import java.util.ResourceBundle;

public final class TransshipmentActManagerValidatorToastResolver extends TransshipmentActValidatorToastResolver {
    public TransshipmentActManagerValidatorToastResolver(ResourceBundle messagesBundle) {
        super(messagesBundle);
    }

    @Override
    public void show(@NonNull TransshipmentActValidatorMessage validationMessage) {
        var detailedMessage = validationMessage.getDetailedMessage();

        if (!validationMessage.isError()) {
            var infoMessage = getFormattedResultMessage(
                    messagesBundle.getString("validationInfoInDocumentWithMessage"),
                    validationMessage.getOuterTransshipmentActNumber(),
                    messagesBundle.getString(detailedMessage.getMessage()));

            ToastAssistant.showInfo(infoMessage);
            return;
        }

        final String errorMessageFormat = "validationErrorInDocumentWithErrorMessage";
        String errorMessage;
        if (!CollectionUtils.isEmpty(detailedMessage.getMessageParams())) {
            var formattedDetailedErrorMessage = MessageFormat.format(
                    messagesBundle.getString(detailedMessage.getMessage()),
                    detailedMessage.getMessageParams().toArray());

            errorMessage = getFormattedResultMessage(
                    messagesBundle.getString(errorMessageFormat),
                    validationMessage.getOuterTransshipmentActNumber(),
                    formattedDetailedErrorMessage);
        } else {
            errorMessage = getFormattedResultMessage(
                    messagesBundle.getString(errorMessageFormat),
                    validationMessage.getOuterTransshipmentActNumber(),
                    messagesBundle.getString(detailedMessage.getMessage()));
        }

        ToastAssistant.showError(errorMessage);
    }

    private String getFormattedResultMessage(String template,
                                             String actNumber,
                                             String errorMessage) {
        return MessageFormat.format(template, actNumber, errorMessage);
    }
}
