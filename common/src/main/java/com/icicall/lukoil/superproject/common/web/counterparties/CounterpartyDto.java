package com.icicall.lukoil.superproject.common.web.counterparties;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.countries.CountryDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.utils.LocalizedNameProvider;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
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

    public boolean hasRole(Role role) {
        return roles.stream()
                .anyMatch(r -> r == role);
    }

    public String getDisplayName(boolean englishEnable) {
        if (englishEnable && !StringUtils.isBlank(getEnglishName())) {
            return getEnglishName();
        }

        return getName();
    }

    public boolean isThirdParty() {
        return hasRole(Role.THIRD_PARTY);
    }
}
