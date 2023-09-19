package com.icicall.lukoil.superproject.common.web.oildensitymassconversiontables;

import lombok.Value;

import java.io.Serializable;
import java.util.UUID;

@Value
public class OilDensityMassConversionTableDto implements Serializable {
    UUID id;
    String name;
    String code;
}
