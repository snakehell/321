package com.icicall.lukoil.superproject.integration.transshipmentacts.in;

import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;

import java.math.BigDecimal;
import java.time.LocalDate;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.isBlank;

public record ActData(String number, LocalDate date, String mtrCode, BigDecimal documentValue, String tankerImo) {

    public CargoType getCargoType() {
        if (!isBlank(mtrCode)) {
            if (KsssCodeConstants.MaterialTechnicalResources.OIL.equalsIgnoreCase(mtrCode)) {
                return CargoType.OIL;
            } else {
                return CargoType.OIL_PRODUCT;
            }
        }
        throw new IllegalStateException("Unknown material technical resource code -> unknown cargo type");
    }
}
