package com.icicall.lukoil.superproject.common.web.utils;

import lombok.NonNull;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;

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

    public static <T> BigDecimal sum(@NonNull Stream<T> itemsStream,
                                     @NonNull Function<T, BigDecimal> mapper) {
        return itemsStream
                .map(mapper)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static BigDecimal getZeroIfNull(BigDecimal value) {
        return value != null
                ? value
                : BigDecimal.ZERO;
    }
}
