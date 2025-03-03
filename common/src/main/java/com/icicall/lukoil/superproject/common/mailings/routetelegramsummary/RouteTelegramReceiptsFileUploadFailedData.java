package com.icicall.lukoil.superproject.common.mailings.routetelegramsummary;

import lombok.NonNull;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Данные файла по типу данных Справка по поставке НП, обработанного с ошибками.
 */
@Value
public class RouteTelegramReceiptsFileUploadFailedData {
    /**
     * Тип уведомления.
     */
    @NonNull
    String notifyType;

    /**
     * Наименование файла.
     */
    String fileName;

    /**
     * Дата и время загрузки.
     */
    LocalDateTime uploadDateTime;

    /**
     * Сообщения.
     */
    Map<MessageType, List<String>> messages;
}
