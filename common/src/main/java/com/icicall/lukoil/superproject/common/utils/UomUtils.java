package com.icicall.lukoil.superproject.common.utils;

import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class UomUtils {
    private static final BigDecimal THOUSAND = new BigDecimal(1000);

    public static BigDecimal getConversionRate(String uomSourceCode, String uomTargetCode) {
        if (KsssCodeConstants.Uom.TON.equals(uomSourceCode) && KsssCodeConstants.Uom.KG.equals(uomTargetCode)) {
            return THOUSAND;
        }
        if (KsssCodeConstants.Uom.KG.equals(uomSourceCode) && KsssCodeConstants.Uom.TON.equals(uomTargetCode)) {
            return BigDecimal.ONE.movePointLeft(3);
        }
        return BigDecimal.ONE;
    }
}
