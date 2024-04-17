package com.icicall.lukoil.superproject.web.utils;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.cargotypes.CargoTypeService;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoTypeClassification;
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
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AvailableCargoTypes {
    final List<CargoType> values;
    final List<CargoTypeClassification> valuesClassifications;

    public AvailableCargoTypes(User currentUser, CargoTypeService cargoTypeService) {
        this.values = cargoTypeService.getAvailableCargoTypes(currentUser.getUsername());
        this.values.sort(Comparator.naturalOrder());

        valuesClassifications = values.stream()
                .map(CargoType::getClassification)
                .distinct()
                .collect(Collectors.toList());
    }

    public List<CargoType> getValues() {
        return Collections.unmodifiableList(values);
    }

    public List<CargoType> getValuesByClassification(CargoTypeClassification chosenClassification) {
        return values.stream()
                .filter(v -> v.getClassification() == chosenClassification)
                .collect(Collectors.toList());
    }

    public List<CargoTypeClassification> getValuesClassifications() {
        return Collections.unmodifiableList(valuesClassifications);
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
