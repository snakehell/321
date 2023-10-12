package com.icicall.lukoil.superproject.domain.main.contracts;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Optional;

/**
 * Секторы (Справочник ИСУ Лукойл).
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Getter
public enum Division {
    /**
     * 00 Общий сектор.
     */
    COMMON("00"),

    /**
     * 10 Нефть.
     */
    OIL("10"),

    /**
     * 20 Нефтепродукты.
     */
    OIL_PRODUCT("20"),

    /**
     * 30 Газ.
     */
    GAS("30"),

    /**
     * 35 Газовый конденсат.
     */
    GAS_CONDENSATE("35"),

    /**
     * 40 Продукция газовой переработки.
     */
    GAS_PROCESSING("40"),

    /**
     * 50 Продукция нефтехимии.
     */
    PETROCHEMICAL("50"),

    /**
     * 60 Побочные продукты.
     */
    BYPRODUCT("60"),

    /**
     * 70 Энергоресурсы.
     */
    ENERGY_RESOURCES("70"),

    /**
     * 80 МТР/Товары.
     */
    PRODUCTS("80"),

    /**
     * 85 Прочие (НВО/ННЗ/Лом).
     */
    OTHERS("85"),

    /**
     * 90 Услуги.
     */
    SERVICES("90");

    private static final List<Division> VALUES = List.of(values());

    String code;

    public static Optional<Division> find(String code) {
        return VALUES.stream()
                .filter(v -> v.getCode().equalsIgnoreCase(code))
                .findAny();
    }
}
