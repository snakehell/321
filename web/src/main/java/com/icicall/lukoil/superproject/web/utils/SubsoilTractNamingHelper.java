package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.subsoillicences.SubsoilLicenceDto;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractDto;
import com.icicall.lukoil.superproject.common.web.enums.LicenceStatus;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.util.Optionals;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Predicate;

import static com.icicall.ideal.idealfaces.el.Functions.getEnumDescriptionFromBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SubsoilTractNamingHelper {
    ResourceBundle enumsBundle;

    public String getTractName(SubsoilTractDto subsoilTract) {
        if (subsoilTract == null) {
            return "";
        }

        SubsoilLicenceDto lastActiveLicence = getLastActiveLicence(subsoilTract);
        if (lastActiveLicence == null) {
            return subsoilTract.getName();
        }

        return String.format("%s (%s%d%s)",
                subsoilTract.getName(),
                lastActiveLicence.getSeries(),
                lastActiveLicence.getNumber(),
                getEnumDescriptionFromBundle(enumsBundle, lastActiveLicence.getType()));
    }

    private SubsoilLicenceDto getLastActiveLicence(@NonNull SubsoilTractDto subsoilTract) {
        if (CollectionUtils.isEmpty(subsoilTract.getSubsoilLicences())) {
            return null;
        }

        return Optionals.firstNonEmpty(
                () -> getByMaxAdditionEndDate(subsoilTract.getSubsoilLicences(),
                        subsoilLicence -> subsoilLicence.getStatus() == LicenceStatus.ACTIVE),
                () -> getByMaxAdditionEndDate(subsoilTract.getSubsoilLicences(), subsoilLicence -> true))
                .orElse(null);
    }

    private Optional<SubsoilLicenceDto> getByMaxAdditionEndDate(@NonNull List<SubsoilLicenceDto> subsoilLicences,
                                                               Predicate<SubsoilLicenceDto> statusFilter) {
        return subsoilLicences.stream()
                .filter(statusFilter)
                .max(Comparator.comparing(SubsoilLicenceDto::getAdditionEndDate));
    }
}
