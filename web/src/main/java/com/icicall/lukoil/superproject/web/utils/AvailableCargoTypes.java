package com.icicall.lukoil.superproject.web.utils;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.cargotypes.CargoTypeService;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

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
}
