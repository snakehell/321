package com.icicall.lukoil.superproject.web.converters.bigdecimals;

import javax.faces.convert.FacesConverter;

@FacesConverter("super.AmountConverter")
public final class AmountConverter extends AbstractBigDecimalConverter {

    @Override
    protected int getScale() {
        return 3;
    }

    @Override
    protected String getPattern() {
        return "#,##0.000";
    }
}
