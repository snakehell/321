package com.icicall.lukoil.superproject.web.cargomovement.toastresolver;

import com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorMessage;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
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
        String message = !CollectionUtils.isEmpty(detailedMessage.getMessageParams())
                ? MessageFormat.format(
                        messagesBundle.getString(detailedMessage.getMessage()),
                        detailedMessage.getMessageParams().toArray())
                : messagesBundle.getString(detailedMessage.getMessage());

        if (!validationMessage.isError()) {
            ToastAssistant.showInfo(message);
            return;
        }

        ToastAssistant.showError(message);
    }
}
