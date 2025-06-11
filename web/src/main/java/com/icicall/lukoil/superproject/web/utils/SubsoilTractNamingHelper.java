package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.subsoillicences.SubsoilLicenceContent;
import com.icicall.lukoil.superproject.common.subsoillicences.SubsoilLicenceDto;
import com.icicall.lukoil.superproject.common.subsoillicences.SubsoilLicenceStatus;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractContent;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractDto;
import com.icicall.lukoil.superproject.common.web.planbatches.SubsoilTractVolumeWithLicenceInfo;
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
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SubsoilTractNamingHelper {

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
                        () -> getByMaxEndDate(subsoilTract.getSubsoilLicences(),
                                subsoilLicence -> subsoilLicence.getStatus() == SubsoilLicenceStatus.ACTIVE),
                        () -> getByMaxEndDate(subsoilTract.getSubsoilLicences(), subsoilLicence -> true))
                .orElse(null);
    }

    private Optional<SubsoilLicenceDto> getByMaxEndDate(@NonNull List<SubsoilLicenceDto> subsoilLicences,
                                                        Predicate<SubsoilLicenceDto> statusFilter) {
        return subsoilLicences.stream()
                .filter(statusFilter)
                .max(Comparator.comparing(SubsoilLicenceDto::getEndDate));
    }

    public String formatSubsoilTractWithLicence(SubsoilTractContent subsoilTract,
                                                SubsoilLicenceContent subsoilLicence) {
        return subsoilLicence == null || !StringUtils.hasText(subsoilLicence.getSeries())
                ? subsoilTract.getName()
                : String.format("%s (%s%s%s)",
                    subsoilTract.getName(),
                    subsoilLicence.getSeries(),
                    subsoilLicence.getNumber(),
                    subsoilLicence.getKind());
    }

    public String formatSubsoilTractWithLicence(List<SubsoilTractVolumeWithLicenceInfo> subsoilTracts) {
        if (CollectionUtils.isEmpty(subsoilTracts)) {
            return "";
        }

        return subsoilTracts.stream()
                .map(tract -> formatSubsoilTractWithLicence(tract, tract))
                .collect(Collectors.joining(" "));
    }
}
