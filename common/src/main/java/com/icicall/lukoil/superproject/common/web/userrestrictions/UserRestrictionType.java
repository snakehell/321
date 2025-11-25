package com.icicall.lukoil.superproject.common.web.userrestrictions;

/**
 * Перечисление с типами пользовательских ограничений.
 */
public enum UserRestrictionType {
    /**
     * Ограничение по типам грузов.
     */
    CARGO_TYPE,

    /**
     * Ограничение по Контрагенту (Производитель).
     */
    PRODUCER,

    /**
     * Ограничение по Району сбыта.
     */
    SALES_PLACE
}
