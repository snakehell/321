package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.lukoil.superproject.application.unloadpoints.UnloadPointService;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionUnloadPointDto;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointDto;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import com.icicall.lukoil.superproject.web.validation.ValidationResult;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import javax.validation.constraints.NotNull;
import java.util.ResourceBundle;
import java.util.UUID;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoadingInstructionUnloadPointEditor {

    final LoadingInstructionUnloadPointCopyStrategy copyStrategy;
    final UnloadPointService unloadPointService;
    final ResourceBundle messagesBundle;

    LoadingInstructionDto loadingInstruction;
    @Getter
    @Setter
    String unloadPointManually;
    @Getter
    @Setter
    UnloadPointDto unloadPoint;
    @Getter
    @Setter
    UnloadPointRadioElement unloadPointRadioElement;
    @Getter
    LoadingInstructionUnloadPointDto loadingInstructionUnloadPoint;
    @Getter
    boolean opened;

    public void close() {
        opened = false;
    }

    public void open() {
        opened = true;
    }

    public void prepare(@NonNull LoadingInstructionUnloadPointDto loadingInstructionUnloadPoint,
                        @NotNull LoadingInstructionDto loadingInstruction) {
        this.loadingInstructionUnloadPoint = copyStrategy.copy(loadingInstructionUnloadPoint);
        this.loadingInstruction = loadingInstruction;
        this.unloadPointRadioElement = UnloadPointRadioElement.FROM_DICTIONARY;

        fillUnloadPoint();
    }

    private void fillUnloadPoint() {
        this.unloadPointManually = null;
        this.unloadPoint = loadingInstructionUnloadPoint.getUnloadPoint();
    }

    public void save() {
        var validationResult = validate();

        if (validationResult.isFailure()) {
            validationResult.getMessages()
                    .stream()
                    .filter(StringUtils::hasText)
                    .map(messagesBundle::getString)
                    .forEach(ToastAssistant::showError);

            return;
        }

        saveUnloadPoint();

        loadingInstruction.getUnloadPoints()
                .remove(loadingInstructionUnloadPoint);

        loadingInstruction.getUnloadPoints()
                .add(loadingInstructionUnloadPoint);

        loadingInstruction.sortUnloadPoints();

        Ajax.oncomplete("closeLoadingInstructionUnloadPointEditor()");
    }

    private ValidationResult validate() {
        if (!isUnloadPointFilled()) {
            return ValidationResult.buildFailureValidationResult("needToSpecifyUnloadPoint");
        }

        return ValidationResult.buildSuccessValidationResult();
    }

    private boolean isUnloadPointFilled() {
        return isUnloadPointManually()
                ? StringUtils.hasText(unloadPointManually)
                : unloadPoint != null;
    }

    private void saveUnloadPoint() {
        if (isUnloadPointManually() && StringUtils.hasText(unloadPointManually)) {
            this.unloadPoint = UnloadPointDto.builder()
                    .id(UUID.randomUUID())
                    .destination(unloadPointManually)
                    .build();
        }

        loadingInstructionUnloadPoint.setUnloadPoint(unloadPoint);
    }

    public void onUnloadPointManuallyChange() {
        if (isDestinationDuplicate()) {
            ToastAssistant.showError(messagesBundle.getString("enteredDestinationAlreadyExists"));
            unloadPointManually = null;
        }
    }

    private boolean isDestinationDuplicate() {
        if (isUnloadPointManually() && StringUtils.hasText(unloadPointManually)) {
            return unloadPointService.findByDestination(unloadPointManually)
                    .isPresent();
        }

        return false;
    }

    private boolean isUnloadPointManually() {
        return unloadPointRadioElement == UnloadPointRadioElement.MANUALLY;
    }

    public enum UnloadPointRadioElement {
        FROM_DICTIONARY,
        MANUALLY
    }
}
