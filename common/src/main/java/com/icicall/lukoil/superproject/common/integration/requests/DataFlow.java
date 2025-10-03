package com.icicall.lukoil.superproject.common.integration.requests;

/**
 * Потоки интеграции.
 */
public enum DataFlow {
    /**
     * Справочник Танкеры.
     */
    TANKERS,

    /**
     * Акты слива, отгрузки и перевалки.
     */
    ACTS,

    /**
     * Акты инвентаризации.
     */
    INVENTORY_ACTS,

    /**
     * Дополнительные документы к актам слива, отгрузки и перевалки.
     */
    ACT_ADDITIONAL_DOCUMENTS,

    /**
     * Плановые партии.
     */
    PLAN_BATCHES,

    /**
     * Задания на платеж.
     */
    PAYMENT_ASSIGNMENTS,

    /**
     * Маршрутные поручения.
     */
    ROUTE_TELEGRAMS,

    /**
     * Фрахтовые расходы.
     */
    FREIGHT_COSTS,

    /**
     * Связь плановых партий.
     */
    PLAN_BATCHES_LINKS,

    /**
     * Справочник Тарифные участки.
     */
    TARIFF_SECTIONS,

    /**
     * Сверка данных актов.
     */
    RECONCILIATIONS,

    /**
     * Танкерные номинации.
     */
    TANKERLOADS,

    /**
     * Запрос на последующие документы для актов слива, отгрузки и перевалки.
     */
    ACT_EXTERNAL_LINKED_DOCUMENTS_REQUEST,

    /**
     * Запрос на последующие документы для фрахтовых расходов.
     */
    FREIGHT_COSTS_EXTERNAL_LINKED_DOCUMENTS_REQUEST,

    /**
     * Запрос на последующие документы для актов инвентаризации.
     */
    INVENTORY_EXTERNAL_LINKED_DOCUMENTS_REQUEST,

    /**
     * Даты транспортных событий для отгрузок.
     */
    TRANSPORT_EVENT_DATES,

    /**
     * Даты транспортных событий для актов отгрузки.
     */
    ACT_TRANSPORT_EVENT_DATES
}
