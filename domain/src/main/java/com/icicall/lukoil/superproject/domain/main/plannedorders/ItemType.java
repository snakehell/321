package com.icicall.lukoil.superproject.domain.main.plannedorders;

/**
 * Тип элемента заявки.
 */
public enum ItemType {
    /**
     * Обычный.
     */
    ORDINARY,
    /**
     * Использование мобильной нефти.
     */
    MOBILE_OIL,
    /**
     * Остатки на начало периода.
     */
    START_OF_THE_PERIOD_REMAINS,
    /**
     * Сдача.
     */
    DELIVERY,
    /**
     * Прием ОГЛ.
     */
    ACCEPTANCE_OGL,
    /**
     * Мобильный остаток.
     */
    MOBILE_LEFTOVERS,
    /**
     * Сторонние ресурсы.
     */
    THIRD_PARTY_RESOURCE,
    /**
     * Биржевые ресурсы.
     */
    EXCHANGE_RESOURCE
}
