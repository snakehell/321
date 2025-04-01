package com.icicall.lukoil.superproject.common.web.supplychains;

/**
 * Тип операции в цепочке.
 */
public enum ChainOperation {
    /**
     * Отгрузка.
     */
    DISPATCH,
    /**
     * Прием.
     */
    RECEIPT,
    /**
     * Излишек.
     */
    SURPLUS,
    /**
     * Недостача.
     */
    SHORTAGE
}
