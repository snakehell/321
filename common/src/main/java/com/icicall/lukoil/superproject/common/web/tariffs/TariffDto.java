package com.icicall.lukoil.superproject.common.web.tariffs;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.currencies.CurrencyDto;
import com.icicall.lukoil.superproject.common.web.enums.Unit;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TariffDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    LocalDate startDate;
    MaterialTechnicalResourceNodeDto serviceType;
    BigDecimal price;
    Unit unit;
    CurrencyDto currency;
    boolean manually;
    @ToString.Exclude
    TariffSectionDto tariffSection;
}
