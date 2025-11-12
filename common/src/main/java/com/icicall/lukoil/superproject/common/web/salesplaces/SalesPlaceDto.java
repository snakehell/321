package com.icicall.lukoil.superproject.common.web.salesplaces;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.countries.CountryDto;
import com.icicall.lukoil.superproject.common.web.utils.LocalizedNameProvider;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class SalesPlaceDto implements Serializable, Identifiable<UUID>, LocalizedNameProvider {
    @EqualsAndHashCode.Include
    UUID id;
    String code;
    String name;
    String fullName;
    String englishName;
    String externalCode;
    CountryDto country;
    CounterpartyDto subConsignee;
    CounterpartyDto consignee;
    Boolean active;
}
