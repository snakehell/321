package com.icicall.lukoil.superproject.web.converters.bigdecimals;

import javax.faces.convert.FacesConverter;

@FacesConverter("super.PercentConverter")
public final class PercentConverter extends AbstractBigDecimalConverter {

    @Override
    protected int getScale() {
        return 2;
    }

    @Override
    protected String getPattern() {
        return "#,##0.00";
    }
}
