package com.icicall.lukoil.superproject.common.contracts;

/**
 * Каналы сбыта (Справочник ИСУ Лукойл?).
 */
public enum DistributionChannel {
    /**
     * 00 Общий канал сбыта.
     */
    COMMON,

    /**
     * 11 ВнРын: Внутригрупповая реализация.
     */
    DOMESTIC_GROUP_SALES,

    /**
     * 12 ВнРын: Третьи лица прочие.
     */
    DOMESTIC_THIRD_PARTY_OTHER,

    /**
     * 13 ВнРын: Третьи лица подрядчики.
     */
    DOMESTIC_THIRD_PARTY_CONTRACTORS,

    /**
     * 21 Экспорт: Внутригрупповая реализация.
     */
    EXPORT_GROUP_SALES,

    /**
     * 22 Экспорт: Третьи лица прочие.
     */
    EXPORT_THIRD_PARTY_OTHER,

    /**
     * 99 Перемещение/списание.
     */
    MOVING_WRITE_OFF
}
