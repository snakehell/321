package com.icicall.lukoil.superproject.common.web.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BigDecimalUtils {
    public static boolean isNullOrZero(BigDecimal value) {
        return value == null || value.signum() == 0;
    }

    public static BigDecimal divide(BigDecimal dividend, BigDecimal divisor, int scale) {
        if (dividend == null || isNullOrZero(divisor)) {
            return null;
        }

        return dividend.divide(divisor, scale, RoundingMode.HALF_UP);
    }

    public static boolean isEqual(BigDecimal value, BigDecimal referenceValue) {
        return isEqual(value, referenceValue, false);
    }

    /**
     * Проверяет, равны ли два значения {@link BigDecimal}, с возможностью учитывать переход из нуля в null.
     *
     * @param value              сравниваемое значение, может быть null
     * @param referenceValue     эталонное значение, с которым выполняется сравнение, может быть null
     * @param checkZeroToNull    если true, то считает переход из 0 в null равным
     * @return true, если значения равны или соответствуют условию перехода из нуля в null
     */
    public static boolean isEqual(BigDecimal value, BigDecimal referenceValue, boolean checkZeroToNull) {
        if (value == null && referenceValue == null) {
            return true;
        }

        if (value != null && referenceValue != null) {
            return value.compareTo(referenceValue) == 0;
        }

        return checkZeroToNull && referenceValue != null && referenceValue.signum() == 0;
    }
}
