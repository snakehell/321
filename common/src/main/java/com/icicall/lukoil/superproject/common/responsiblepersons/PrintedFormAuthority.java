package com.icicall.lukoil.superproject.common.responsiblepersons;

public enum PrintedFormAuthority {

    /**
     * Подписант в транспортном заказе.
     */
    TRANSPORTATION_ORDER_SIGNATORY,

    /**
     * Исполнитель в транспортном заказе.
     */
    TRANSPORTATION_ORDER_EXECUTIVE,

    /**
     * Подписант в подтверждении НПЗ.
     */
    REFINERY_CONFIRMATION_SIGNATORY,

    /**
     * Исполнитель в подтверждении НПЗ.
     */
    REFINERY_CONFIRMATION_EXECUTIVE,

    /**
     * Исполнитель в погрузочной инструкции.
     */
    LOADING_INSTRUCTION_SIGNATORY,

    /**
     * Адресат в погрузочной инструкции.
     */
    LOADING_INSTRUCTION_ADDRESSEE,

    /**
     * Ответственное лицо в отчете "Сводка по экспорту".
     */
    EXPORT_SUMMARY_RESPONSIBLE,

    /**
     * Исполнитель в отчете "Сводка по экспорту".
     */
    EXPORT_SUMMARY_EXECUTIVE,

    /**
     * Ответственное лицо в отчете "Исполнение контрактов".
     */
    CONTRACTS_FULFILLMENT_RESPONSIBLE,

    /**
     * Исполнитель в месячной заявке на транспортировку.
     */
    PLANNED_ORDER_EXECUTIVE,

    /**
     * Подписант в месячной заявке на транспортировку.
     */
    PLANNED_ORDER_SIGNATORY
}
