package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.tankers.TankerDto;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;
import java.util.Collection;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA;

@FacesConverter("super.tankersConverter")
public class TankersConverter implements Converter<Collection<TankerDto>> {
    @Override
    public Collection<TankerDto> getAsObject(FacesContext context, UIComponent component, String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Collection<TankerDto> tankers) {
        return tankers.stream()
                .map(TankerDto::getEnglishName)
                .collect(Collectors.joining(COMMA));
    }
}
