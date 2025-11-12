package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.common.web.utils.LocalizedNameProvider;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.view.ViewScoped;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LocalizedNameConverter implements Converter<LocalizedNameProvider> {

    LocaleController localeController;

    @Override
    public LocalizedNameProvider getAsObject(FacesContext context, UIComponent component, String string) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, LocalizedNameProvider object) {
        return object.getLocalizedName(localeController.getLocale());
    }
}
