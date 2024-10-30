package com.icicall.lukoil.superproject.domain.main.counterparties;

/**
 * Роли контрагента.
 */
public enum Role {
    /**
     * НПЗ.
     */
    NPZ,

    /**
     * НГДО.
     */
    NGDO,

    /**
     * Владелец ресурса.
     */
    RESOURCE_OWNER,

    /**
     * ОГЛ.
     */
    LGO,

    /**
     * Грузополучатель.
     */
    CONSIGNEE,

    /**
     * Третье лицо.
     */
    THIRD_PARTY,

    /**
     * Продавец.
     */
    SELLER,

    /**
     * Инспектор.
     */
    INSPECTOR,

    /**
     * Владелец графика.
     */
    SCHEDULE_OWNER,

    /**
     * Субгрузополучатель.
     */
    SUB_CONSIGNEE
}
