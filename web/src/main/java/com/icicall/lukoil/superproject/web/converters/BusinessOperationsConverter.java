package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;
import java.util.Collection;
import java.util.stream.Collectors;

@FacesConverter("super.BusinessOperationsConverter")
public class BusinessOperationsConverter implements Converter<Collection<BusinessOperationDto>> {
    @Override
    public Collection<BusinessOperationDto> getAsObject(FacesContext context, UIComponent component, String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getAsString(FacesContext context,
                              UIComponent component,
                              Collection<BusinessOperationDto> businessOperations) {

        return businessOperations.stream()
                .map(BusinessOperationDto::getCode)
                .collect(Collectors.joining(", "));
    }
}
