package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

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

    public static Optional<AmountDto> findAdditionalAmount(List<AmountDto> amounts, String ksssCode) {
        return amounts.stream()
                .filter(am -> am.getUom().getCode().equals(ksssCode))
                .findAny();
    }
}
