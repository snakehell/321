package com.icicall.lukoil.superproject.web.cargomovement.toastresolver;

import com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorMessage;
import lombok.NonNull;

import java.util.ResourceBundle;

public abstract class TransshipmentActValidatorToastResolver {
    protected ResourceBundle messagesBundle;

    public TransshipmentActValidatorToastResolver(ResourceBundle messagesBundle) {
        this.messagesBundle = messagesBundle;
    }

    public abstract void show(@NonNull TransshipmentActValidatorMessage validationMessage);
}
