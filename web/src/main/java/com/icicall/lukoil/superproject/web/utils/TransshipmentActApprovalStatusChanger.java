package com.icicall.lukoil.superproject.web.utils;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.web.cargomovement.toastresolver.TransshipmentActManagerValidatorToastResolver;
import com.icicall.lukoil.superproject.web.cargomovement.toastresolver.TransshipmentActValidatorToastResolver;
import com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidator;
import com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorHolder;
import com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorMessage;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransshipmentActApprovalStatusChanger implements Serializable {
    final TransshipmentActValidator transshipmentActValidator;
    final TransshipmentActService transshipmentActService;
    final TransshipmentActValidatorToastResolver toastResolver;
    final User userWithEnclosedInformation;

    public TransshipmentActApprovalStatusChanger(ResourceBundle messagesBundle,
                                                 TransshipmentActValidator transshipmentActValidator,
                                                 TransshipmentActService transshipmentActService,
                                                 UserService userService,
                                                 User user) {
        this.transshipmentActValidator = transshipmentActValidator;
        this.transshipmentActService = transshipmentActService;

        toastResolver = new TransshipmentActManagerValidatorToastResolver(messagesBundle);
        userWithEnclosedInformation = userService.build(user.getId(), true);
    }

    public void change(List<UUID> selectedIds, ApprovalStatus approvalStatus) {
        selectedIds.stream()
                .map(transshipmentActService::get)
                .peek(act -> act.setApprovalStatus(approvalStatus))
                .filter(this::isPassedValidation)
                .map(act -> transshipmentActService.save(act,
                        userWithEnclosedInformation.getEnclosedInformation().getCompanyId()))
                .filter(requestResult -> !CollectionUtils.isEmpty(requestResult.getMessages()))
                .forEach(this::processValidationMessage);
    }

    private boolean isPassedValidation(TransshipmentActDto transshipmentAct) {
        var validatorValuesHolder = new TransshipmentActValidatorHolder(transshipmentAct);
        var validationMessages = transshipmentActValidator.validateTransshipmentAct(validatorValuesHolder);

        if (CollectionUtils.isEmpty(validationMessages)) {
            return true;
        }

        for (var message : validationMessages) {
            if (!message.isEmpty()) {
                message.setOuterTransshipmentActNumber(transshipmentAct.getNumber());
                toastResolver.show(message);

                if (message.isError()) {
                    Faces.validationFailed();
                    return false;
                }
            }
        }

        return true;
    }

    private void processValidationMessage(RequestResult<TransshipmentActDto> requestResult) {
        for (String message : requestResult.getMessages()) {
            var validationMessage = requestResult.isSuccess()
                    ? TransshipmentActValidatorMessage.buildInfoMessage(message)
                    : TransshipmentActValidatorMessage.buildErrorMessage(message);

            validationMessage.setOuterTransshipmentActNumber(
                    extractField(requestResult.getEntity(), TransshipmentActDto::getNumber));

            toastResolver.show(validationMessage);

            if (validationMessage.isError()) {
                Faces.validationFailed();
            }
        }
    }
}
