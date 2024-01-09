package com.icicall.lukoil.superproject.web.cargomovement.toastresolver;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorMessage;
import lombok.NonNull;
import org.springframework.util.CollectionUtils;

import java.text.MessageFormat;
import java.util.ResourceBundle;

public final class TransshipmentActEditorValidatorToastResolver extends TransshipmentActValidatorToastResolver {
    public TransshipmentActEditorValidatorToastResolver(ResourceBundle messagesBundle) {
        super(messagesBundle);
    }

    @Override
    public void show(@NonNull TransshipmentActValidatorMessage validationMessage) {
        var detailedMessage = validationMessage.getDetailedMessage();

        if (!validationMessage.isError()) {
            Toasts.showInfo(messagesBundle.getString(detailedMessage.getMessage()));
            return;
        }

        String errorMessage;
        if (!CollectionUtils.isEmpty(detailedMessage.getMessageParams())) {
            errorMessage = MessageFormat.format(
                    messagesBundle.getString(detailedMessage.getMessage()),
                    detailedMessage.getMessageParams().toArray());
        } else {
            errorMessage = messagesBundle.getString(detailedMessage.getMessage());
        }

        Toasts.showError(errorMessage);
    }
}
