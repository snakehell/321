package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import org.springframework.stereotype.Component;

@Component
public class CargoTypeFilterConverter implements WorkplaceFilterConverter<CargoType> {

    @Override
    public String convertToRaw(CargoType type) {
        return type != null
                ? type.name()
                : null;
    }

    @Override
    public CargoType convertToValue(String name) {
        return name != null
                ? CargoType.valueOf(name)
                : null;
    }
}
