package com.icicall.lukoil.superproject.common.web.oildensitymassconversiontables;

import com.icicall.lukoil.superproject.common.web.enums.BarrelRoundingMode;
import lombok.Value;

import java.io.Serializable;
import java.util.UUID;

@Value
public class OilDensityMassConversionTableDto implements Serializable {
    UUID id;
    String name;
    String code;
    BarrelRoundingMode roundingMode;
}
