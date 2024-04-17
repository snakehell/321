package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoTypeClassification;
import org.springframework.stereotype.Component;

@Component
public class CargoTypeClassificationFilterConverter implements WorkplaceFilterConverter<CargoTypeClassification> {
    @Override
    public String convertToRaw(CargoTypeClassification type) {
        return type != null
                ? type.name()
                : null;
    }

    @Override
    public CargoTypeClassification convertToValue(String name) {
        return name != null
                ? CargoTypeClassification.valueOf(name)
                : null;
    }
}
