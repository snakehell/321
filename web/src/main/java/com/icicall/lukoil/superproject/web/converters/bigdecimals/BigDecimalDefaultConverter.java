package com.icicall.lukoil.superproject.web.converters.bigdecimals;

import javax.faces.convert.FacesConverter;
import java.math.BigDecimal;

@FacesConverter(forClass = BigDecimal.class)
public final class BigDecimalDefaultConverter extends AbstractBigDecimalConverter {}
