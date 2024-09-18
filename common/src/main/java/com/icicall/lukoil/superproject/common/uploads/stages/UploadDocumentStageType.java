package com.icicall.lukoil.superproject.common.uploads.stages;

public enum UploadDocumentStageType {
    /**
     * Разбор файла.
     */
    PARSING,

    /**
     * Обработка данных.
     */
    PROCESSING,

    /**
     * Сохранение данных.
     */
    SAVING
}
