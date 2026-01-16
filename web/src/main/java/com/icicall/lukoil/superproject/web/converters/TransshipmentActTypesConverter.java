package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;
import java.util.Collection;
import java.util.stream.Collectors;

@FacesConverter("super.TransshipmentActTypesConverter")
public class TransshipmentActTypesConverter implements Converter<Collection<TransshipmentActTypeDto>> {

    @Override
    public Collection<TransshipmentActTypeDto> getAsObject(FacesContext context, UIComponent component, String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getAsString(FacesContext context,
                              UIComponent component,
                              Collection<TransshipmentActTypeDto> transshipmentActTypes) {

        return transshipmentActTypes.stream()
                .map(TransshipmentActTypeDto::getName)
                .collect(Collectors.joining(", "));
    }
}
