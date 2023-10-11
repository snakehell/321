package com.icicall.lukoil.superproject.web.converters;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.BigDecimalConverter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

import static com.icicall.lukoil.superproject.web.utils.FormatUtils.formatDecimalValue;

@Component
@SessionScope
public class BigDecimalCommaConverter extends BigDecimalConverter {

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }

        String formattedValue = value.replace(",", ".")
                .replaceAll("\\p{Z}", "");

        BigDecimal decimal = (BigDecimal) super.getAsObject(context, component, formattedValue);

        return Optional.ofNullable(decimal)
                .map(d -> d.setScale(5, RoundingMode.HALF_UP))
                .orElse(null);
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        return formatDecimalValue("#,##0.#####", (BigDecimal) value);
    }
}
