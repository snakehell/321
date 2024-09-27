package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters.BarrelParametersPrintedFormType;
import org.jooq.impl.EnumConverter;

public class BarrelParametersPrintedFormTypeConverter extends EnumConverter<String, BarrelParametersPrintedFormType> {
    public BarrelParametersPrintedFormTypeConverter() {
        super(String.class, BarrelParametersPrintedFormType.class);
    }
}
