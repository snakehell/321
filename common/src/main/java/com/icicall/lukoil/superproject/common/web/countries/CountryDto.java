package com.icicall.lukoil.superproject.common.web.countries;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.utils.LocalizedNameProvider;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CountryDto implements Serializable, Identifiable<UUID>, LocalizedNameProvider {
    UUID id;
    String code;
    String name;
    String englishName;
    String isoAlpha2Code;
    String isoAlpha3Code;
}
