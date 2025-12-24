package com.icicall.lukoil.superproject.domain.main.transshipmentacts;

/**
 * Показатели качества нефти/нефтепродуктов.
 */
public enum QualityIndicator {
    /**
     * Номер таблицы конвертации.
     */
    CONVERSION_TABLE_NUMBER,

    /**
     * Плотность нефти при 15 °C.
     */
    DENSITY_15,

    /**
     * Плотность нефти при 20 °C.
     */
    DENSITY_20,

    /**
     * Содержание воды (массовая доля), %.
     */
    MASS_FRACTION_WATER,

    /**
     * Содержание механических примесей (массовая доля), %.
     */
    MASS_FRACTION_SEDIMENTS,

    /**
     * Содержание серы (массовая доля), %.
     */
    MASS_FRACTION_SULFUR,

    /**
     * Содержание хлорсод. солей (массовая доля), %.
     */
    MASS_FRACTION_CHLORINE_SALTS,

    /**
     * Содержание хлорсод. солей (массовая концентрация), мг/дм³.
     */
    MASS_FRACTION_CHLORINE_SALTS_MG,

    /**
     * Метод округления для расчета баррелей.
     */
    BARREL_ROUNDING_MODE,

    /**
     * Фактическая влажность.
     */
    ACTUAL_HUMIDITY,

    /**
     * Приведенная влажность.
     */
    REDUCED_HUMIDITY
}
