package com.icicall.lukoil.superproject.common.web.volumeweightrecalculationparams;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import lombok.Builder;
import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

@Value
@Builder
public class VolumeWeightRecalculationParamDto implements Serializable, Identifiable<UUID> {
    UUID id;
    String code;
    BigDecimal value;
    UomDto uom;
}
