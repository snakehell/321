package com.icicall.lukoil.superproject.common.web.planbatches;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

/**
 * Тип плановой партии.
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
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
    PURCHASING_BATCH;

    public boolean isOilProduct() {
        return this == OIL_PRODUCTS || this == AGENT_OIL_PRODUCTS;
    }
}
