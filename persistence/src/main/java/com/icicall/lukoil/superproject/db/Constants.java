package com.icicall.lukoil.superproject.db;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Constants {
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

    public static final int TANKERLOAD_SINCE_DATE_SEARCH_RANGE_IN_DAYS = 10;
}
