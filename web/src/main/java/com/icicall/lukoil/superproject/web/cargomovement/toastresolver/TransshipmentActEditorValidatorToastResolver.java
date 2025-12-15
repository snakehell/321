package com.icicall.lukoil.superproject.web.cargomovement.toastresolver;

import com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorMessage;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.NonNull;

import java.util.Optional;
import java.util.ResourceBundle;

public final class TransshipmentActEditorValidatorToastResolver extends TransshipmentActValidatorToastResolver {
    public TransshipmentActEditorValidatorToastResolver(ResourceBundle messagesBundle) {
        super(messagesBundle);
    }

    @Override
    public void show(@NonNull TransshipmentActValidatorMessage validationMessage) {
        String message = Optional.ofNullable(validationMessage.getDetailedMessage())
                .map(dm -> dm.getFormattedMessage(messagesBundle))
                .orElseThrow(() -> new IllegalStateException("Detailed message is missing"));

        if (!validationMessage.isError()) {
            ToastAssistant.showInfo(message);
            return;
        }

        ToastAssistant.showError(message);
    }
}
