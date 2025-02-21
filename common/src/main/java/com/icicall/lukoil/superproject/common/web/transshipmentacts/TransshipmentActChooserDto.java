package com.icicall.lukoil.superproject.common.web.transshipmentacts;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActContent;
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
public class TransshipmentActChooserDto implements Serializable, Identifiable<UUID>, TransshipmentActContent {
    @EqualsAndHashCode.Include
    UUID id;
    String number;
    LocalDate date;
    BigDecimal volume;
    BigDecimal remains;
}
