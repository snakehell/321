package com.icicall.lukoil.superproject.common.web.cargomovement;

/**
 * Тип документа.
 */
public enum Operation {
    /**
     * Прием.
     */
    RECEIPT {
        @Override
        public Operation getNextOperation() {
            return DISPATCH;
        }
    },

    /**
     * Отгрузка.
     */
    DISPATCH {
        @Override
        public Operation getNextOperation() {
            return RECEIPT;
        }
    };

    public abstract Operation getNextOperation();
}
