package com.icicall.lukoil.superproject.web.dictionaries.tankers;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.tankers.TankerNameDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubSubTypeDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubTypeDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerTypeDto;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import com.icicall.lukoil.superproject.web.validators.PeriodValidator;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Faces;
import org.omnifaces.util.Messages;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.isBlank;
import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankerEditor implements EditorController<TankerDto> {
    final TankerService service;
    final TankerTypes tankerTypes;
    final ResourceBundle messagesBundle;
    final User currentUser;

    @Getter
    TankerDto tanker;
    @Getter
    List<TankerTypeDto> tankerTypesList;
    @Getter
    List<TankerSubTypeDto> tankerSubTypesList;
    @Getter
    List<TankerSubSubTypeDto> tankerSubSubTypesList;

    @Getter
    List<TankerNameDto> tankerNames = new ArrayList<>();

    @Override
    public void prepare(TankerDto tanker) {
        this.tanker = tanker;
        fillTankerTypes();

        prepareTankerNames();
    }

    private void fillTankerTypes() {
        tankerTypesList = tankerTypes.getTypes();
        tankerSubTypesList = tankerTypes.getSubTypesByType(tanker.getType());
        tankerSubSubTypesList = tankerTypes.getSubSubTypesByType(tanker.getType(), tanker.getSubType());
    }

    private void prepareTankerNames() {
        tankerNames.clear();

        if (CollectionUtils.isEmpty(tanker.getTankerNames())) {
            createEmptyTankerNameRow();
            return;
        }

        tankerNames.addAll(tanker.getTankerNames());
        tankerNames.sort(getTankerNamesComparator());

        if (tanker.getId() != null) {
            List<UUID> uses = service.getUsedTankerNames(tanker.getId());
            for (TankerNameDto name : tankerNames) {
                name.setUsed(uses.contains(name.getId()));
            }
        }
    }

    private Comparator<TankerNameDto> getTankerNamesComparator() {
        return Comparator.comparing(TankerNameDto::getSinceDate, Comparator.reverseOrder());
    }

    public void validate() {
        TankerNameDateValidator tankerNameDateValidator = new TankerNameDateValidator(tankerNames);

        var validationResult = tankerNameDateValidator.isValidTankerNameDates();
        if (validationResult.isFailure()) {
            ToastAssistant.showError(messagesBundle.getString(validationResult.getBundleKey()));
            Faces.validationFailed();
        }
    }

    @Override
    public void save() {
        tanker.setTankerNames(tankerNames);

        RequestResult<TankerDto> result = service.save(tanker, currentUser.getFullName());

        if (result.isFailure()) {
            val messages = Objects.requireNonNullElse(result.getMessages(), List.<String>of())
                    .stream()
                    .filter(StringUtils::hasText)
                    .collect(Collectors.joining(LINE_BREAK));
            ToastAssistant.showError(messagesBundle.getString(messages));
            Messages.addGlobalError(messages);
        }
    }

    public void onTankerTypeChange() {
        tanker.setSubType(null);
        tankerSubTypesList = tankerTypes.getSubTypesByType(tanker.getType());

        onTankerSubTypeChange();
    }

    public void onTankerSubTypeChange() {
        tanker.setSubSubType(null);
        tankerSubSubTypesList = tankerTypes.getSubSubTypesByType(tanker.getType(), tanker.getSubType());

        if (tankerSubSubTypesList.size() == 1) {
            tanker.setSubSubType(tankerSubSubTypesList.get(0));
        }
    }

    public boolean isSubSubTypeFieldRequired() {
        return tanker != null && tanker.getType() != null
                && ((tanker.getSubType() == null && !tanker.getType().isSubSubTypeNullable())
                || (tanker.getSubType() != null && !tanker.getSubType().isSubSubTypeNullable()));
    }

    public boolean isSubTypeFieldRequired() {
        return tanker != null
                && tanker.getType() != null
                && !tanker.getType().isSubTypeNullable();
    }

    public void createEmptyTankerNameRow() {
        tankerNames.add(0, new TankerNameDto());
    }

    public void removeTankerNameRow(TankerNameDto positionToRemove) {
        tankerNames.remove(positionToRemove);
    }

    public void onSinceDateChange(TankerNameDto updatedTankerName) {
        String validationMessage =
                PeriodValidator.isSinceAfterTill(updatedTankerName.getSinceDate(), updatedTankerName.getTillDate())
                        ? "invalidSinceDateAfterTill"
                        : null;

        if (!isBlank(validationMessage)) {
            ToastAssistant.showError(messagesBundle.getString(validationMessage));
            updatedTankerName.setSinceDate(null);
            return;
        }

        updatePreviousTillDateByUpdatedTankerName(updatedTankerName);
    }

    private void updatePreviousTillDateByUpdatedTankerName(TankerNameDto updatedTankerName) {
        int currentTankerNameIndex = tankerNames.indexOf(updatedTankerName);
        if (currentTankerNameIndex >= tankerNames.size() - 1) {
            return;
        }

        TankerNameDto nextTankerName = tankerNames.get(currentTankerNameIndex + 1);

        if (updatedTankerName.getSinceDate() == null || nextTankerName.getSinceDate() == null) {
            return;
        }

        if (updatedTankerName.getSinceDate().isAfter(nextTankerName.getSinceDate())) {
            nextTankerName.setTillDate(updatedTankerName.getSinceDate().minusDays(1));
        }
    }

    public void onTillDateChange(TankerNameDto updatedTankerName) {
        String validationMessage =
                PeriodValidator.isSinceAfterTill(updatedTankerName.getSinceDate(), updatedTankerName.getTillDate())
                        ? "invalidTillDateBeforeSince"
                        : null;

        if (!isBlank(validationMessage)) {
            ToastAssistant.showError(messagesBundle.getString(validationMessage));
            updatedTankerName.setTillDate(null);
        }
    }
}
