package com.icicall.lukoil.superproject.web.converters.bigdecimals;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.FacesConverter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

import static com.icicall.lukoil.superproject.common.utils.Constants.THOUSAND;
import static com.icicall.lukoil.superproject.web.utils.FormatUtils.formatDecimalValue;

@FacesConverter("super.tonsToKilogramsConverter")
public class TonsToKilogramsConverter extends javax.faces.convert.BigDecimalConverter {

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }

        String formattedValue = value.replace(",", ".")
                .replaceAll("\\p{Z}", "");

        BigDecimal decimal = (BigDecimal) super.getAsObject(context, component, formattedValue);

        return Optional.ofNullable(decimal)
                .map(d -> d.setScale(3, RoundingMode.HALF_UP).multiply(THOUSAND))
                .orElse(null);
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        return formatDecimalValue("#,##0.000", ((BigDecimal) value)
                .divide(THOUSAND, 3, RoundingMode.HALF_UP));
    }
}
