package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.enums.Unit;
import org.jooq.impl.EnumConverter;

public class UnitConverter extends EnumConverter<String, Unit> {
    public UnitConverter() {
        super(String.class, Unit.class);
    }
}
