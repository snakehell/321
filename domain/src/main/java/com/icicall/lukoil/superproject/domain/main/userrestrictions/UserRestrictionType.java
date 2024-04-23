package com.icicall.lukoil.superproject.domain.main.userrestrictions;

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
     * Ограничение по доступным для выбора Нефтепродуктам.
     */
    PRODUCT,

    /**
     * Ограничение по пунктам отправления и назначения.
     */
    ROUTE_NODES,

    /**
     * Ограничение по условиям отгрузки.
     */
    SHIPMENT_CONDITION
}
