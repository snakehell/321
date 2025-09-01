package com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AvailableDistribution {
    UUID actId;
    LocalDate date;
    String number;
    BigDecimal volume;
    BigDecimal actRemains;
    Boolean previousActsExists;
    Boolean nextActsExists;
}
