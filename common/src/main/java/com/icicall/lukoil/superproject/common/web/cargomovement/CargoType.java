package com.icicall.lukoil.superproject.common.web.cargomovement;

import com.icicall.lukoil.superproject.common.contracts.Division;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

/**
 * Тип груза.
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum CargoType {

    /**
     * Нефть.
     */
    OIL(Division.OIL, CargoTypeClassification.MATERIAL),

    /**
     * Нефтепродукт.
     */
    OIL_PRODUCT(Division.OIL_PRODUCT, CargoTypeClassification.PRODUCTS),

    /**
     * Газовый конденсат.
     */
    GAS_CONDENSATE(Division.GAS, CargoTypeClassification.MATERIAL),

    /**
     * Природный газ.
     */
    NATURAL_GAS(Division.GAS, CargoTypeClassification.PRODUCTS);

    Division division;
    CargoTypeClassification classification;
}
