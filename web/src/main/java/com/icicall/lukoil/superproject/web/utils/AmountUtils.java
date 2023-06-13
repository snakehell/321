package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;

import java.math.BigDecimal;
import java.util.Objects;

public class AmountUtils {
    public static BigDecimal getVolumeByUomKsssCode(AmountDto amount, String ksssCode) {
        if (amount == null) {
            return null;
        }

        UomDto uom = amount.getUom();
        if (uom != null && Objects.equals(uom.getCode(), ksssCode)) {
            return amount.getValue();
        }

        return null;
    }
}
