package com.icicall.lukoil.superproject.common.web.requests;

public enum RequestStatus {
    /**
     * Ожидает обработки/отправки.
     */
    POSTED,
    /**
     * Запрос обработан без передачи.
     */
    SKIPPED_TRANSFER,
    /**
     * Ошибка валидации.
     */
    NOT_VALID_TO_TRANSFER,
    /**
     * Произошла ошибка при передаче.
     */
    FAILED_TRANSFER,
    /**
     * Передан успешно.
     */
    SENT,
    /**
     * Пришел ответ об обработке.
     */
    RESPONSE_RECEIVED,
    /**
     * Пришел ответ о возникшей ошибке при обработке.
     */
    ERROR,
    /**
     * Пришел ответ об успешной обработке.
     */
    SUCCESS,
    /**
     * Статус запроса неизвестен.
     */
    UNKNOWN
}
