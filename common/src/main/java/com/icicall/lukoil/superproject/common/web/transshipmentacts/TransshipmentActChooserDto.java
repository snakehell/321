package com.icicall.lukoil.superproject.common.web.transshipmentacts;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TransshipmentActChooserDto implements Serializable, Identifiable<UUID>, DocumentInfo {
    @EqualsAndHashCode.Include
    UUID id;
    String number;
    LocalDate date;
    BigDecimal volume;
    BigDecimal remains;
}
