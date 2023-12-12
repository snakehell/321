package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.OilQualityIndicator;
import org.jooq.impl.EnumConverter;

public class OilQualityIndicatorConverter extends EnumConverter<String, OilQualityIndicator> {
    public OilQualityIndicatorConverter() {
        super(String.class, OilQualityIndicator.class);
    }
}
