package com.icicall.lukoil.superproject.web.converters.bigdecimals;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.BigDecimalConverter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import java.util.function.UnaryOperator;

import static com.icicall.lukoil.superproject.web.utils.FormatUtils.formatDecimalValue;

public abstract class AbstractBigDecimalConverter extends BigDecimalConverter {

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }

        String formattedValue = value.replace(",", ".")
                .replaceAll("\\p{Z}", "");

        BigDecimal decimal = (BigDecimal) super.getAsObject(context, component, formattedValue);

        return Optional.ofNullable(decimal)
                .map(val -> val.setScale(getScale(), getRoundingMode()))
                .map(objectBigDecimalMapper())
                .orElse(null);
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        return formatDecimalValue(getPattern(), stringBigDecimalMapper().apply((BigDecimal) value));
    }

    protected int getScale() {
        return 5;
    }

    protected RoundingMode getRoundingMode() {
        return RoundingMode.HALF_UP;
    }

    protected String getPattern() {
        return "#,##0.#####";
    }

    protected UnaryOperator<BigDecimal> objectBigDecimalMapper() {
        return UnaryOperator.identity();
    }

    protected UnaryOperator<BigDecimal> stringBigDecimalMapper() {
        return UnaryOperator.identity();
    }
}
