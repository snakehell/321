package com.icicall.lukoil.superproject.common;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class KsssCodeConstants {
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class ShipmentCondition {
        public static final String RAILWAY = "1";
        public static final String STANDARD = "2";
        public static final String GAS_STATION = "3";
        public static final String AUTO = "4";
        public static final String TANK = "5";
        public static final String PIPE = "6";
        public static final String RIVER = "7";
        public static final String AIR = "8";
        public static final String SEA = "11";
        public static final String MULTIMODAL = "10";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Uom {
        public static final String TON = "122";
        public static final String BARREL = "267";
        public static final String TON_ASTM = "2553";
        public static final String TON_GROSS = "388";
        public static final String KG_PER_CUBIC_METER = "35";
        public static final String CELSIUS = "212";
        public static final String KG = "117";
        public static final String GRAM_PER_CUBIC_CENTIMETER = "41";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class CargoTypes {
        public static final String OIL = "602050200000000";
        public static final String GAS_CONDENSATE = "602050100000000";
        public static final String OIL_PRODUCT = "602010000000000";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Counterparties {
        public static final String LUKOIL_COUNTERPARTY_CODE = "1071";
        public static final String TRANSNEFT_COUNTERPARTY_CODE = "2179";
        public static final String LUKOIL_CHERNOMORYE_CODE = "1037";
        public static final String LITASCO_SA = "164509";
        public static final String LITASCO_MIDDLE_EAST_DMCC = "200870";
        public static final String LUKOIL_ASIA_PACIFIC_PTE_LTD = "80291";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class MaterialTechnicalResources {
        public static final String OIL = "2054";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class OilTypes {
        public static final String OIL_GOST_TU = "5604";
    }
}
