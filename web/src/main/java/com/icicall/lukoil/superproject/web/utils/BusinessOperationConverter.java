package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;
import java.util.List;
import java.util.stream.Collectors;

@FacesConverter("BusinessOperationConverter")
public class BusinessOperationConverter implements Converter {
    @Override
    public BusinessOperationDto getAsObject(FacesContext context, UIComponent component, String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        List<BusinessOperationDto> businessOperationDtos = (List<BusinessOperationDto>) value;

        return businessOperationDtos.stream()
                .map(BusinessOperationDto::getCode)
                .collect(Collectors.joining(", "));
    }
}
