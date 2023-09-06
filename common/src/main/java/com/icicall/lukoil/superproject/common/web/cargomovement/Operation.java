package com.icicall.lukoil.superproject.common.web.cargomovement;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Тип документа.
 */
@AllArgsConstructor
public enum Operation {
    /**
     * Прием.
     */
    RECEIPT(2) {
        @Override
        public Operation getNextOperation() {
            return DISPATCH;
        }
    },

    /**
     * Отгрузка.
     */
    DISPATCH(1) {
        @Override
        public Operation getNextOperation() {
            return RECEIPT;
        }
    };

    @Getter
    private final Integer sortNumber;

    public abstract Operation getNextOperation();
}
