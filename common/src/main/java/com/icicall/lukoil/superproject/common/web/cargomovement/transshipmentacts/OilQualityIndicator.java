package com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts;

/**
 * Показатели качества нефти.
 */
public enum OilQualityIndicator {
    /**
     * Номер таблицы конвертации.
     */
    CONVERSION_TABLE_NUMBER,

    /**
     * Температура материала.
     */
    MATERIAL_TEMPERATURE,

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
     * Содержание солей (массовая доля), %.
     */
    MASS_FRACTION_SALTS,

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
    MASS_FRACTION_CHLORINE_SALTS_MG
}
