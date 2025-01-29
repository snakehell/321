package com.icicall.lukoil.superproject.common.web.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

import static com.icicall.lukoil.superproject.common.utils.Constants.HUNDRED;

/**
 * Размерность.
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Getter
public enum Unit {
    /**
     * (100 т-км) за 100 тонно-километров.
     */
    TKM_100(HUNDRED),

    /**
     * (1 т-км) за 1 тонно-километр.
     */
    TKM_1(BigDecimal.valueOf(1)),

    /**
     * (100 т) за 100 тонн.
     */
    T_100(HUNDRED),

    /**
     * (1 т) За 1 тонну.
     */
    T_1(BigDecimal.valueOf(1));

    BigDecimal coefficient;
}
