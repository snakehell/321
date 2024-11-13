package com.icicall.lukoil.superproject.db;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Constants {
    /**
     * Справочник ТН "Статусы".
     */
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class ShippingDocumentStatuses {
        /**
         * Статус "Исполняется".
         */
        public static final String SHIPPING = "5";

        /**
         * Статус "Выполнен".
         */
        public static final String SHIPPED = "6";

        /**
         * Статус "Закрыт по факту исполнения".
         */
        public static final String COMPLETED = "14";

        /**
         * Статус "Исполнить в объеме".
         */
        public static final String VOLUME_CHANGED = "15";
    }

    public static final int TANKERLOAD_SINCE_DATE_SEARCH_RANGE_IN_DAYS = 10;
    public static final int DEFAULT_SHOULDER_NUMBER = 1;
    public static final int DEFAULT_GROUP_NUMBER = 0;
    public static final int DEFAULT_STEP = 0;
    public static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
}
