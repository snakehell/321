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
        if (!validationMessage.isError()) {
            ToastAssistant.showInfo(formatMessage("validationInfoInDocumentWithMessage",
                    validationMessage));
            return;
        }

        ToastAssistant.showError(formatMessage("validationErrorInDocumentWithErrorMessage",
                validationMessage));
    }

    private String formatMessage(String messageFormat, TransshipmentActValidatorMessage validationMessage) {
        var detailedMessage = validationMessage.getDetailedMessage();

        if (!CollectionUtils.isEmpty(detailedMessage.getMessageParams())) {
            var formattedDetailedInfoMessage = MessageFormat.format(
                    messagesBundle.getString(detailedMessage.getMessage()),
                    detailedMessage.getMessageParams().toArray());

            return getFormattedResultMessage(
                    messagesBundle.getString(messageFormat),
                    validationMessage.getOuterTransshipmentActNumber(),
                    formattedDetailedInfoMessage);
        } else {
            return getFormattedResultMessage(
                    messagesBundle.getString(messageFormat),
                    validationMessage.getOuterTransshipmentActNumber(),
                    messagesBundle.getString(detailedMessage.getMessage()));
        }
    }

    private String getFormattedResultMessage(String template,
                                             String actNumber,
                                             String errorMessage) {
        return MessageFormat.format(template, actNumber, errorMessage);
    }
}
