package com.icicall.lukoil.superproject.web.converters.bigdecimals;

import javax.faces.convert.FacesConverter;

@FacesConverter("super.DensityConverter")
public final class DensityConverter extends AbstractBigDecimalConverter {

    @Override
    protected int getScale() {
        return 4;
    }

    @Override
    protected String getPattern() {
        return "#,##0.0000";
    }
}
