package com.icicall.lukoil.superproject.common.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Constants {
    public static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    public static final BigDecimal LINKAGE_ERROR_RATE = BigDecimal.valueOf(0.001);
    public static final BigDecimal THOUSAND = BigDecimal.valueOf(1000);
    public static final String UNKNOWN_TANKER = "TBN";
}
