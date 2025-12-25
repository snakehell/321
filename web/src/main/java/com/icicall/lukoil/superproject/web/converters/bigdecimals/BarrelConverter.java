package com.icicall.lukoil.superproject.web.converters.bigdecimals;

import javax.faces.convert.FacesConverter;
import java.math.RoundingMode;

@FacesConverter("super.BarrelConverter")
public final class BarrelConverter extends AbstractBigDecimalConverter {

    @Override
    protected int getScale() {
        return 3;
    }

    @Override
    protected RoundingMode getRoundingMode() {
        return RoundingMode.DOWN;
    }

    @Override
    protected String getPattern() {
        return "#,##0.000";
    }
}
