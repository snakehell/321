package com.icicall.lukoil.superproject.domain.main.enums;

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
