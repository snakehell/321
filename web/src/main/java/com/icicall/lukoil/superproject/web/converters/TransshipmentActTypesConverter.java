package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;
import java.util.List;
import java.util.stream.Collectors;

@FacesConverter("TransshipmentActTypesConverter")
public class TransshipmentActTypesConverter implements Converter {

    @Override
    public BusinessOperationDto getAsObject(FacesContext context, UIComponent component, String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        List<TransshipmentActTypeDto> transshipmentActTypes = (List<TransshipmentActTypeDto>) value;

        return transshipmentActTypes.stream()
                .map(TransshipmentActTypeDto::getName)
                .collect(Collectors.joining(", "));
    }
}
