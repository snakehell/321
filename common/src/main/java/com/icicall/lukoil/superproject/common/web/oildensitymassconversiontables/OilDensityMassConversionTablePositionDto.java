package com.icicall.lukoil.superproject.common.web.oildensitymassconversiontables;

import lombok.Builder;
import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

@Value
@Builder
public class OilDensityMassConversionTablePositionDto implements Serializable {
    UUID id;
    OilDensityMassConversionTableDto oilDensityMassConversionTable;
    BigDecimal density20;
    BigDecimal density15;
    BigDecimal oilDensityAtDegreeApi;
    BigDecimal kbbl;
}
