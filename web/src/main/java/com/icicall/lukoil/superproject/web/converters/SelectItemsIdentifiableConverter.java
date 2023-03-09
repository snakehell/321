package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.Identifiable;
import org.omnifaces.converter.SelectItemsConverter;
import org.springframework.stereotype.Component;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import java.util.Optional;

/**
 * Конвертер для selectOneMenu/selectManyMenu.
 * Примечание: Если будет отсутствовать itemLabel и itemValue в SelectOneMenu/SelectManyMenu вылетит NPE - это из-за
 * особенности работы omnifaces.SelectItemsConverter.
 */
@Component
public class SelectItemsIdentifiableConverter extends SelectItemsConverter {

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        return Optional.ofNullable(value)
                .filter(v -> v instanceof Identifiable)
                .map(v -> (Identifiable) v)
                .map(Identifiable::getId)
                .map(Object::toString)
                .orElseGet(() -> super.getAsString(context, component, value));
    }
}
