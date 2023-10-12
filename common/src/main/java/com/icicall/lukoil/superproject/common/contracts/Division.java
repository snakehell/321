package com.icicall.lukoil.superproject.common.contracts;

/**
 * Секторы (Справочник ИСУ Лукойл).
 */
public enum Division {
    /**
     * 00 Общий сектор.
     */
    COMMON,

    /**
     * 10 Нефть.
     */
    OIL,

    /**
     * 20 Нефтепродукты.
     */
    OIL_PRODUCT,

    /**
     * 30 Газ.
     */
    GAS,

    /**
     * 35 Газовый конденсат.
     */
    GAS_CONDENSATE,

    /**
     * 40 Продукция газовой переработки.
     */
    GAS_PROCESSING,

    /**
     * 50 Продукция нефтехимии.
     */
    PETROCHEMICAL,

    /**
     * 60 Побочные продукты.
     */
    BYPRODUCT,

    /**
     * 70 Энергоресурсы.
     */
    ENERGY_RESOURCES,

    /**
     * 80 МТР/Товары.
     */
    PRODUCTS,

    /**
     * 85 Прочие (НВО/ННЗ/Лом).
     */
    OTHERS,

    /**
     * 90 Услуги.
     */
    SERVICES
}
