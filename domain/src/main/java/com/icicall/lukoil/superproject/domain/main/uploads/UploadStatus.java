package com.icicall.lukoil.superproject.domain.main.uploads;

/**
 * Статус загрузки/обработки.
 */
public enum UploadStatus {
    /**
     * Ошибка при разборе файла.
     */
    PARSING_ERROR,
    /**
     * Файл разобран успешно.
     */
    PARSED,
    /**
     * Ошибка при обработке.
     */
    PROCESSING_ERROR,
    /**
     * Обработано с ошибками.
     */
    PARTIALLY_PROCESSED,
    /**
     * Обработано успешно.
     */
    PROCESSED,
    /**
     * Ошибка при загрузке.
     */
    ERROR_ON_SAVE,
    /**
     * Загружено успешно.
     */
    SUCCESS,
    /**
     * Системная ошибка.
     */
    SYS_ERROR,
    /**
     * Загружено (без обработки).
     */
    SKIPPED
}
