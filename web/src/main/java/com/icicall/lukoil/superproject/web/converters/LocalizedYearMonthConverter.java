package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.web.utils.FormatUtils;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;
import java.time.YearMonth;
import java.util.Locale;

@FacesConverter("super.LocalizedYearMonthConverter")
public class LocalizedYearMonthConverter implements Converter<YearMonth> {
    @Override
    public String getAsString(FacesContext context, UIComponent component, YearMonth value) {
        Locale locale = context.getViewRoot().getLocale();

        return FormatUtils.getLocalizedYearMonth(value, locale);
    }

    @Override
    public YearMonth getAsObject(FacesContext context, UIComponent component, String value) {
        throw new UnsupportedOperationException();
    }
}
