package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.downloadreports.oilquality.OilQualityType;
import org.jooq.impl.EnumConverter;

public class OilQualityTypeConverter extends EnumConverter<String, OilQualityType> {
    public OilQualityTypeConverter() {
        super(String.class, OilQualityType.class);
    }
}
