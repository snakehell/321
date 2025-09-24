package com.icicall.lukoil.superproject.integration.transshipmentacts.in;

import lombok.Value;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * Качественные характеристики.
 */
@Value
@FieldNameConstants
public class QualityIndicators {
    /**
     * Плотность при 20 °C.
     */
    BigDecimal density20;

    /**
     * Содержание воды (массовая доля), %.
     */
    BigDecimal massFractionWater;

    /**
     * Содержание серы (массовая доля), %.
     */
    BigDecimal massFractionSulfur;

    /**
     * Содержание механических примесей (массовая доля), %.
     */
    BigDecimal massFractionSediments;

    /**
     * Содержание хлорсод. солей (массовая доля), %.
     */
    BigDecimal massFractionChlorineSalts;

    /**
     * Содержание хлорсод. солей (массовая концентрация), мг/дм³.
     */
    BigDecimal massFractionChlorineSaltsMg;
}
