package com.icicall.lukoil.superproject.integration.transshipmentacts;

import com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.NoSuchElementException;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
class DataMapper {
    static TransshipmentActDto.Operation convert(Operation operation) {
        if (operation == null) {
            return null;
        }

        switch (operation) {
            case RECEIPT:   return TransshipmentActDto.Operation.RECEIPT;
            case DISPATCH:   return TransshipmentActDto.Operation.DISPATCH;
            default:    throw new NoSuchElementException("Unexpected enum constant: " + operation);
        }
    }

    static String convert(OilQualityIndicator oilQualityIndicator) {
        if (oilQualityIndicator == null) {
            return null;
        }

        switch (oilQualityIndicator) {
            case CONVERSION_TABLE_NUMBER:   return "CUSTPARCHAR1";
            case MATERIAL_TEMPERATURE:      return "MTTMP";
            case MASS_FRACTION_WATER:       return "H2ORATIO";
            case MASS_FRACTION_SEDIMENTS:   return "BSWCN";
            case MASS_FRACTION_SULFUR:      return "ZZ_SULFUR";
            case MASS_FRACTION_CHLORINE_SALTS:       return "CUSTPARFLOAT1";
            case MASS_FRACTION_CHLORINE_SALTS_MG:   return "ZZ_SALTCHLOR";
            default:                        return null;
        }
    }
}
