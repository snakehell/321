package com.icicall.lukoil.superproject.common.web.cargomovement;

import com.icicall.lukoil.superproject.common.KsssCodeConstants;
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
    OIL(KsssCodeConstants.CargoTypes.OIL, Division.OIL, CargoTypeClassification.MATERIAL),

    /**
     * Нефтепродукт.
     */
    OIL_PRODUCT(KsssCodeConstants.CargoTypes.OIL_PRODUCT, Division.OIL_PRODUCT, CargoTypeClassification.PRODUCTS),

    /**
     * Газовый конденсат.
     */
    GAS_CONDENSATE(KsssCodeConstants.CargoTypes.GAS_CONDENSATE, Division.GAS, CargoTypeClassification.MATERIAL);

    String code;
    Division division;
    CargoTypeClassification classification;

    public static CargoType getByCode(String code) {
        if (KsssCodeConstants.CargoTypes.OIL.equals(code)) {
            return OIL;
        }
        if (KsssCodeConstants.CargoTypes.GAS_CONDENSATE.equals(code)) {
            return GAS_CONDENSATE;
        }
        if (KsssCodeConstants.CargoTypes.OIL_PRODUCT.equals(code)) {
            return OIL_PRODUCT;
        }
        return null;
    }
}
