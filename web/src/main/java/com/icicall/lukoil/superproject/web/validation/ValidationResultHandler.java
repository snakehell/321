package com.icicall.lukoil.superproject.web.validation;

import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;
import java.util.function.Consumer;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ValidationResultHandler {
    ResourceBundle messagesBundle;

    public void handle(ValidationResult validationResult) {
        if (validationResult.isFailure()) {
            show(validationResult, ToastAssistant::showError);
        } else if (validationResult.isWarning()) {
            show(validationResult, ToastAssistant::showInfo);
        }
    }

    private void show(ValidationResult validationResult, Consumer<String> messageHandler) {
        validationResult.getMessages()
                .stream()
                .filter(StringUtils::hasText)
                .map(messagesBundle::getString)
                .forEach(messageHandler);
    }
}
