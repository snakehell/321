package com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;

import java.util.Arrays;
import java.util.List;

/**
 * Показатели качества нефти/нефтепродуктов.
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum QualityIndicator {
    /**
     * Номер таблицы конвертации.
     */
    CONVERSION_TABLE_NUMBER(CargoType.OIL),

    /**
     * Плотность нефти при 15 °C.
     */
    DENSITY_15(CargoType.OIL),

    /**
     * Плотность нефти при 20 °C.
     */
    DENSITY_20(CargoType.OIL),

    /**
     * Содержание воды (массовая доля), %.
     */
    MASS_FRACTION_WATER(CargoType.OIL),

    /**
     * Содержание механических примесей (массовая доля), %.
     */
    MASS_FRACTION_SEDIMENTS(CargoType.OIL),

    /**
     * Содержание серы (массовая доля), %.
     */
    MASS_FRACTION_SULFUR(CargoType.OIL),

    /**
     * Содержание хлорсод. солей (массовая доля), %.
     */
    MASS_FRACTION_CHLORINE_SALTS(CargoType.OIL),

    /**
     * Содержание хлорсод. солей (массовая концентрация), мг/дм³.
     */
    MASS_FRACTION_CHLORINE_SALTS_MG(CargoType.OIL),

    /**
     * Метод округления для расчета баррелей.
     */
    BARREL_ROUNDING_MODE(CargoType.OIL),

    /**
     * Фактическая влажность.
     */
    ACTUAL_HUMIDITY(CargoType.OIL_PRODUCT),

    /**
     * Приведенная влажность.
     */
    REDUCED_HUMIDITY(CargoType.OIL_PRODUCT);

    CargoType cargoType;

    public static List<QualityIndicator> getIndicatorsBy(CargoType cargoType,
                                                         @NonNull List<QualityIndicator> excludable) {
        return Arrays.stream(values())
                .filter(qualityIndicator -> !excludable.contains(qualityIndicator)
                        && qualityIndicator.getCargoType() == cargoType)
                .toList();
    }
}
