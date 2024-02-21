package com.icicall.lukoil.superproject.web.dictionaries.tankers;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.tankers.TankerNameDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubSubTypeDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubTypeDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerTypeDto;
import com.icicall.lukoil.superproject.web.tankers.TankerTypes;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankerEditor implements EditorController<TankerDto> {
    final TankerService service;
    final TankerTypes tankerTypes;
    final ResourceBundle messagesBundle;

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

        prepareTankerNamesTable();
    }

    private void fillTankerTypes() {
        tankerTypesList = tankerTypes.getTypes();
        tankerSubTypesList = tankerTypes.getSubTypesByType(tanker.getType());
        tankerSubSubTypesList = tankerTypes.getSubSubTypesByType(tanker.getType(), tanker.getSubType());
    }

    private void prepareTankerNamesTable() {
        tankerNames.clear();

        if (CollectionUtils.isEmpty(tanker.getTankerNames())) {
            var tankerName = new TankerNameDto();
            tankerName.setActiveName(true);
            tankerNames.add(tankerName);
            return;
        }

        tankerNames.addAll(tanker.getTankerNames());
        tankerNames.sort(getTankerNamesComparator());

        TankerNameDto activeTankerName = tankerNames.get(0);
        activeTankerName.setActiveName(true);
    }

    private Comparator<TankerNameDto> getTankerNamesComparator() {
        return Comparator.comparing(TankerNameDto::getSinceDate, Comparator.reverseOrder());
    }

    public void validate() {
        TankerNameDateValidator tankerNameDateValidator = new TankerNameDateValidator(tankerNames);

        var validationResult = tankerNameDateValidator.isValidTankerNameDates();
        if (validationResult.isFailure()) {
            Toasts.showError(messagesBundle.getString(validationResult.getMessageFromBundle()), Duration.ofSeconds(5));
            Faces.validationFailed();
        }
    }

    @Override
    public void save() {
        tankerNames.sort(getTankerNamesComparator());

        updateActiveNameSign();
        setActualTankerNameInfo();

        tanker.setTankerNames(tankerNames);

        service.save(tanker);
    }

    private void setActualTankerNameInfo() {
        var activeTankerName = tankerNames.get(0);

        tanker.setEnglishName(activeTankerName.getEnglishName());
        tanker.setName(activeTankerName.getName());
        tanker.setNameStartDate(activeTankerName.getSinceDate());
        tanker.setNameEndDate(activeTankerName.getTillDate());
    }

    private void updateActiveNameSign() {
        resetActiveNameSign();

        Optional.ofNullable(tankerNames.get(0))
                .ifPresent(actual -> actual.setActiveName(true));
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
        resetActiveNameSign();

        TankerNameDto newTankerName = new TankerNameDto();
        newTankerName.setActiveName(true);

        tankerNames.add(0, newTankerName);
    }

    private void resetActiveNameSign() {
        tankerNames.stream()
                .filter(TankerNameDto::isActiveName)
                .findAny()
                .ifPresent(tankerName -> tankerName.setActiveName(false));
    }

    public void onSinceDateChange(TankerNameDto updatedTankerName) {
        if (!validateSinceDate(updatedTankerName)) {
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

        if (updatedTankerName.getSinceDate().compareTo(nextTankerName.getSinceDate()) > 0) {
            nextTankerName.setTillDate(updatedTankerName.getSinceDate().minusDays(1));
        }
    }

    private boolean validateSinceDate(TankerNameDto updatedTankerName) {
        LocalDate updatedSinceDate = updatedTankerName.getSinceDate();
        LocalDate tillDate = updatedTankerName.getTillDate();

        if (tillDate != null && updatedSinceDate.compareTo(tillDate) > 0) {
            Toasts.showError(messagesBundle.getString("invalidTankerNameSinceDateAfterTill"));
            updatedTankerName.setSinceDate(null);
            return false;
        }

        return true;
    }

    public void validateTillDate(TankerNameDto updatedTankerName) {
        LocalDate updatedTillDate = updatedTankerName.getTillDate();
        LocalDate sinceDate = updatedTankerName.getSinceDate();

        if (sinceDate != null && updatedTillDate.compareTo(sinceDate) < 0) {
            Toasts.showError(messagesBundle.getString("invalidTankerNameTillDateBeforeSince"));
            updatedTankerName.setTillDate(null);
        }
    }
}
