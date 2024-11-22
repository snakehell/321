package com.icicall.lukoil.superproject.common.web.transportationorders;

public enum TransportationOrderOperationType {
    /**
     * Создание заказа на транспортировку.
     */
    CREATION,

    /**
     * Корректировка заказа на транспортировку с созданием новой записи Заказа.
     */
    CORRECTION,

    /**
     * Корректировка последней версии заказа с перезаписью существующего Заказа.
     */
    OVERWRITE;
}
