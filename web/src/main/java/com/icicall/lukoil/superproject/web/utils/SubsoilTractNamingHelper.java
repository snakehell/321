package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.subsoillicences.SubsoilLicenceContent;
import com.icicall.lukoil.superproject.common.subsoillicences.SubsoilLicenceDto;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractContent;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractDto;
import com.icicall.lukoil.superproject.common.web.enums.LicenceStatus;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.util.Optionals;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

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

        return formatSubsoilTractWithLicence(subsoilTract, lastActiveLicence);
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

    public String formatSubsoilTractWithLicence(SubsoilTractContent subsoilTract,
                                                 SubsoilLicenceContent subsoilLicence) {
        return subsoilLicence == null || !StringUtils.hasText(subsoilLicence.getSeries())
                ? subsoilTract.getName()
                : String.format("%s (%s%d%s)",
                    subsoilTract.getName(),
                    subsoilLicence.getSeries(),
                    subsoilLicence.getNumber(),
                    getEnumDescriptionFromBundle(enumsBundle, subsoilLicence.getType()));
    }
}
