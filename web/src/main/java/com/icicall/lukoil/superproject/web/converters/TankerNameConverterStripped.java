package com.icicall.lukoil.superproject.web.converters;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.FacesConverter;

@FacesConverter("super.TankerNameConverter")
public class TankerNameConverterStripped extends StrippedStringConverter {

    @Override
    public String getAsObject(FacesContext context, UIComponent component, String value) {
        String afterStrip = super.getAsObject(context, component, value);

        return afterStrip == null
                ? null
                : afterStrip.toUpperCase();
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, String value) {
        return value;
    }
}
