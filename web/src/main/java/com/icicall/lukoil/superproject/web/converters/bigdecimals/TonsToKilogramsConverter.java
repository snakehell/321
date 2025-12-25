package com.icicall.lukoil.superproject.web.converters.bigdecimals;

import javax.faces.convert.FacesConverter;
import java.math.BigDecimal;
import java.util.function.UnaryOperator;

import static com.icicall.lukoil.superproject.common.utils.Constants.THOUSAND;

@FacesConverter("super.TonsToKilogramsConverter")
public final class TonsToKilogramsConverter extends AbstractBigDecimalConverter {

    @Override
    protected int getScale() {
        return 3;
    }

    @Override
    protected String getPattern() {
        return "#,##0.000";
    }

    @Override
    protected UnaryOperator<BigDecimal> objectBigDecimalMapper() {
        return val -> val.multiply(THOUSAND);
    }

    @Override
    protected UnaryOperator<BigDecimal> stringBigDecimalMapper() {
        return val -> val.divide(THOUSAND, getScale(), getRoundingMode());
    }
}
