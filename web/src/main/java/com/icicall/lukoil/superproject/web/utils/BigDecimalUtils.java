package com.icicall.lukoil.superproject.web.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static java.math.BigDecimal.ZERO;

public class BigDecimalUtils {
    public static boolean isNullOrZero(BigDecimal value) {
        return value == null || value.compareTo(ZERO) == 0;
    }

    public static BigDecimal divide(BigDecimal dividend, BigDecimal divisor, int scale) {
        if (dividend == null || isNullOrZero(divisor)) {
            return null;
        }

        return dividend.divide(divisor, scale, RoundingMode.HALF_UP);
    }
}
