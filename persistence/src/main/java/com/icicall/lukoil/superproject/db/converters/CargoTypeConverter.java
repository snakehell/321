package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import org.jooq.impl.EnumConverter;

public class CargoTypeConverter extends EnumConverter<String, CargoType> {
    public CargoTypeConverter() {
        super(String.class, CargoType.class);
    }
}
