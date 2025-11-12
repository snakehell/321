package com.icicall.lukoil.superproject.common.web.counterparties;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.countries.CountryDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.utils.LocalizedNameProvider;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CounterpartyDto implements Serializable, Identifiable<UUID>, LocalizedNameProvider {
    @EqualsAndHashCode.Include
    UUID id;
    String code;
    String name;
    String shortName;
    String fullName;
    String englishName;
    String address;
    String postAddress;
    String phone;
    String okpo;
    String inn;
    String railwayCode;
    boolean active;
    CountryDto country;
    @Builder.Default
    List<Role> roles = new ArrayList<>();
    @Builder.Default
    List<RouteNodeDto> linkedRouteNodes = new ArrayList<>();
    @Builder.Default
    List<CounterpartyHistoryDto> histories = new ArrayList<>();

    public boolean hasRole(Role role) {
        return roles.stream()
                .anyMatch(r -> r == role);
    }

    public String getDisplayName(boolean englishEnable) {
        return getDisplayName(englishEnable, null);
    }

    public String getDisplayName(Locale locale, boolean englishEnable, LocalDate displayDate) {
        return getDisplayName(englishEnable || Locale.ENGLISH.equals(locale), displayDate);
    }

    public String getDisplayName(boolean englishEnable, LocalDate displayDate) {
        return findHistoryOnDate(displayDate)
                .map(h -> h.getDisplayName(englishEnable))
                .or(() -> Optional.ofNullable(englishName)
                        .filter(s -> englishEnable))
                .orElse(name);
    }

    private Optional<CounterpartyHistoryDto> findHistoryOnDate(LocalDate displayDate) {
        if (displayDate == null) {
            return Optional.empty();
        }
        return histories.stream()
                .filter(h -> !displayDate.isAfter(h.getEndDate()) && !displayDate.isBefore(h.getStartDate()))
                .findFirst();
    }

    public boolean isThirdParty() {
        return hasRole(Role.THIRD_PARTY);
    }
}
