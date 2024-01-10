package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.web.cargomovement.ShipmentStatus;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.view.ViewScoped;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.icicall.ideal.idealfaces.el.Functions.getEnumDescriptionFromBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentStatusesConverter implements Converter<List<ShipmentStatus>> {
    ResourceBundle enumsBundle;

    @Override
    public List<ShipmentStatus> getAsObject(FacesContext context, UIComponent component, String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    @SuppressWarnings("unchecked")
    public String getAsString(FacesContext context, UIComponent component, List<ShipmentStatus> shipmentStatuses) {
        return CollectionUtils.isEmpty(shipmentStatuses)
                ? ""
                : shipmentStatuses.stream()
                .map(s -> getEnumDescriptionFromBundle(enumsBundle, s))
                .collect(Collectors.joining(", "));
    }
}
