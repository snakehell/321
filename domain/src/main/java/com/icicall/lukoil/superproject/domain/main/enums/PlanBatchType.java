package com.icicall.lukoil.superproject.domain.main.enums;

/**
 * Тип плановой партии.
 */
public enum PlanBatchType {

    /**
     * Нефтепродукты.
     */
    OIL_PRODUCTS,

    /**
     * Комиссионная нефть с транспортировкой.
     */
    COMMISSION_OIL_WITH_TRANSPORTATION,

    /**
     * Комиссионная нефть без транспортировки.
     */
    COMMISSION_OIL_WITHOUT_TRANSPORTATION,

    /**
     * Агентская нефть.
     */
    AGENT_OIL,

    /**
     * Агентские нефтепродукты.
     */
    AGENT_OIL_PRODUCTS,

    /**
     * Закупочная партия.
     */
    PURCHASING_BATCH
}
