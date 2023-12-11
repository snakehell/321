package com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class VolumeWeightRecalculationParamDto implements Serializable, Identifiable<UUID> {
    @Builder.Default
    UUID id = UUID.randomUUID();
    OilQualityIndicator qualityIndicator;
    String stringValue;
    BigDecimal value;
    UomDto uom;
}
