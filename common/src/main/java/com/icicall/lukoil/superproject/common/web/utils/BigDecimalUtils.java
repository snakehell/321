package com.icicall.lukoil.superproject.common.web.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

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

    /**
     * Проверяет, равны ли два значения {@link BigDecimal}, с возможностью учитывать переход из нуля в null.
     *
     * @param amount             текущее значение, может быть null
     * @param previousAmount     предыдущее значение, может быть null
     * @param checkZeroToNull    если true, то считает переход из 0 в null равным
     * @return true, если значения равны или соответствуют условию перехода из нуля в null
     */
    public static boolean isEqual(BigDecimal amount, BigDecimal previousAmount, boolean checkZeroToNull) {
        if (Objects.equals(amount, previousAmount)) {
            return true;
        }

        return checkZeroToNull && previousAmount != null && previousAmount.signum() == 0 && amount == null;
    }
}
