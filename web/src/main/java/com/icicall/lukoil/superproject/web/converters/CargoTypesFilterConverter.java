package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import org.jooq.tools.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

@Component
public class CargoTypesFilterConverter implements WorkplaceFilterConverter<Collection<CargoType>> {
    private static final String DELIMITER = ", ";

    @Override
    public String convertToRaw(Collection<CargoType> cargoTypes) {
        if (CollectionUtils.isEmpty(cargoTypes)) {
            return null;
        }

        return cargoTypes.stream()
                .map(Enum::name)
                .collect(Collectors.joining(DELIMITER));
    }

    @Override
    public Collection<CargoType> convertToValue(String raw) {
        if (StringUtils.isBlank(raw)) {
            return null;
        }

        return Arrays.stream(raw.split(DELIMITER))
                .map(CargoType::valueOf)
                .collect(Collectors.toList());
    }
}
