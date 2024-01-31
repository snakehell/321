package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.idealfaces.el.Functions;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.view.ViewScoped;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoTypesConverter implements Converter<List<CargoType>> {
    ResourceBundle enumsBundle;

    @Override
    public List<CargoType> getAsObject(FacesContext context, UIComponent component, String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, List<CargoType> cargoTypes) {
        if (CollectionUtils.isEmpty(cargoTypes)) {
            return "";
        }

        return cargoTypes.stream()
                .sorted()
                .map(cargoType -> Functions.getEnumDescriptionFromBundle(enumsBundle, cargoType))
                .collect(Collectors.joining(", "));
    }
}
