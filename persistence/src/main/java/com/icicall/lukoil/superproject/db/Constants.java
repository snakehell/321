package com.icicall.lukoil.superproject.db;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Constants {

    /**
     * Справочник КССС "Категория движения ТМЦ".
     */
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class MoveCategories {
        /**
         * Категория движения "передано для ответхранения (перемещенные)".
         */
        public static final String RESPONSIBLE_STORAGE = "1";

        /**
         * Категория движения "передано для ответхранения (перемещенные)".
         */
        public static final String FOR_OWN_NEEDS = "42";

        /**
         * Категория движения "для дальнейшей транспортировки".
         */
        public static final String FOR_FURTHER_TRANSPORTATION = "78";
    }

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
}
