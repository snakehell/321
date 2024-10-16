package com.icicall.lukoil.superproject.domain.main.enums;

import java.util.List;
import java.util.Optional;

/**
 * Размерность.
 */
public enum Unit {
    /**
     * (100 т-км) за 100 тонно-километров.
     */
    TKM_100,

    /**
     * (1 т-км) за 1 тонно-километр.
     */
    TKM_1,

    /**
     * (100 т) за 100 тонн.
     */
    T_100,

    /**
     * (1 т) За 1 тонну.
     */
    T_1;

    private static final List<Unit> VALUES = List.of(values());

    public static Optional<Unit> find(String code) {
        return VALUES.stream()
                .filter(v -> v.name().equalsIgnoreCase(code))
                .findAny();
    }
}
