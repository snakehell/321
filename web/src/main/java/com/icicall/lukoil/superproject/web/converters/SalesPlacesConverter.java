package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;
import java.util.Collection;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA;

@FacesConverter("super.SalesPlacesConverter")
public class SalesPlacesConverter implements Converter<Collection<SalesPlaceDto>> {

    @Override
    public Collection<SalesPlaceDto> getAsObject(FacesContext facesContext, UIComponent uiComponent, String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getAsString(FacesContext facesContext,
                              UIComponent uiComponent,
                              Collection<SalesPlaceDto> salesPlaces) {

        return salesPlaces.stream()
                .map(SalesPlaceDto::getName)
                .collect(Collectors.joining(COMMA));
    }
}
