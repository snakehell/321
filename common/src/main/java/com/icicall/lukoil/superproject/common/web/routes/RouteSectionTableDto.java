package com.icicall.lukoil.superproject.common.web.routes;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.Comparator;
import java.util.List;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RouteSectionTableDto implements Serializable {
    CounterpartyDto serviceProvider;
    List<RouteSectionDto> routeSections;

    public int getMinOrdinalNumberFromSections() {
        return routeSections.stream()
                .min(Comparator.comparing(RouteSectionDto::getOrdinal))
                .map(RouteSectionDto::getOrdinal)
                .orElse(Integer.MAX_VALUE);
    }
}
