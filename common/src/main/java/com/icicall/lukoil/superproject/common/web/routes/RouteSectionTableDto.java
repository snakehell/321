package com.icicall.lukoil.superproject.common.web.routes;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.Comparator;
import java.util.List;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class RouteSectionTableDto implements Serializable {
    @EqualsAndHashCode.Include
    CounterpartyDto serviceProvider;
    List<RouteSectionDto> routeSections;

    public Integer getMinOrdinalNumberFromSections() {
        return routeSections.stream()
                .min(Comparator.comparing(RouteSectionDto::getOrdinal))
                .map(RouteSectionDto::getOrdinal)
                .orElse(null);
    }

    public Integer getMaxOrdinalNumberFromSections() {
        return routeSections.stream()
                .max(Comparator.comparing(RouteSectionDto::getOrdinal))
                .map(RouteSectionDto::getOrdinal)
                .orElse(null);
    }
}
