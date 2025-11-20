package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.filtering;
import static java.util.stream.Collectors.maxBy;
import static java.util.stream.Collectors.toList;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TariffHelper {
    public static List<TariffDto> getTariffsFilteredByDate(List<TariffDto> tariffs,
                                                           LocalDate date) {
        return tariffs.stream()
                .collect(Collectors.groupingBy(TariffDto::getServiceType,
                        filtering(t -> t.getStartDate().isBefore(date) || t.getStartDate().isEqual(date),
                                maxBy(Comparator.comparing(TariffDto::getStartDate)))))
                .values()
                .stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(toList());
    }
}
