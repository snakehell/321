package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;
import java.util.List;
import java.util.stream.Collectors;

@FacesConverter("BusinessOperationsConverter")
public class BusinessOperationsConverter implements Converter {
    @Override
    public BusinessOperationDto getAsObject(FacesContext context, UIComponent component, String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    @SuppressWarnings("unchecked")
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        List<BusinessOperationDto> businessOperations = (List<BusinessOperationDto>) value;

        return businessOperations.stream()
                .map(BusinessOperationDto::getCode)
                .collect(Collectors.joining(", "));
    }
}
