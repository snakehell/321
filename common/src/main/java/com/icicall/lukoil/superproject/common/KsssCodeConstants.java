package com.icicall.lukoil.superproject.common;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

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
        public static final String SEA = "9";
        public static final String MULTIMODAL = "10";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Uom {
        public static final String TON = "122";
        public static final String BARREL = "267";
        public static final String TON_ASTM = "ТА_";
        public static final String TON_GROSS = "388";
        public static final String KG_PER_CUBIC_METER = "35";
        public static final String CELSIUS = "212";
        public static final String KG = "117";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class CargoTypes {
        public static final String OIL = "602050200000000";
        public static final String GAS_CONDENSATE = "602050100000000";
        public static final String OIL_PRODUCT = "602010000000000";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class PlanBatchTypes {
        public static final List<String> OIL_PRODUCTS = List.of("501010");
        public static final List<String> COMMISSION_OIL_WITH_TRANSPORTATION =
                List.of("102010", "102020", "102030");
        public static final List<String> COMMISSION_OIL_WITHOUT_TRANSPORTATION = List.of("102040", "102050");
        public static final List<String> AGENT_OIL = List.of("302010", "302020", "302030", "301010");
        public static final List<String> PURCHASING_BATCH = List.of("201010", "201020", "201030");
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Counterparties {
        public static final String LUKOIL_COUNTERPARTY_CODE = "1071";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class MaterialTechnicalResources {
        public static final String OIL = "2054";
    }
}
