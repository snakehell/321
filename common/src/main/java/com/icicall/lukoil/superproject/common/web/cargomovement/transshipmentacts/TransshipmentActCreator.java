package com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts;

/**
 * Источник создания актов перевалки.
 */
public enum TransshipmentActCreator {
    /**
     * Пользовательский ввод.
     */
    USER,
    /**
     * Загрузка конвертера.
     */
    CONVERTER,
    /**
     * Загрузка по интеграции.
     */
    INTEGRATION
}
