package com.icicall.lukoil.superproject.web.utils;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.cargotypes.CargoTypeService;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AvailableCargoTypes {
    List<CargoType> values;

    public AvailableCargoTypes(User currentUser, CargoTypeService cargoTypeService) {
        this.values = cargoTypeService.getAvailableCargoTypes(currentUser.getUsername());
        this.values.sort(Comparator.naturalOrder());
    }

    public List<CargoType> getValues() {
        return Collections.unmodifiableList(values);
    }

    public List<CargoType> getValuesByBusinessOperation(BusinessOperationDto businessOperation) {
        if (businessOperation == null
                || CollectionUtils.isEmpty(values)
                || CollectionUtils.isEmpty(businessOperation.getCargoTypes())) {

            return Collections.emptyList();
        }

        return businessOperation.getCargoTypes()
                .stream()
                .filter(values::contains)
                .sorted(Comparator.naturalOrder())
                .collect(Collectors.toUnmodifiableList());
    }

    public boolean isAvailable(CargoType cargoType) {
        return values.contains(cargoType);
    }
}
