package com.icicall.lukoil.superproject.common.mailings.routetelegramreconciliation;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.NonNull;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Данные файла по типу данных Сверка МП, обработанного с ошибками.
 */
@Value
public class RouteTelegramReconciliationFileUploadFailedData {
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
     * Тип груза.
     */
    CargoType cargoType;

    /**
     * Сообщения.
     */
    Map<MessageType, List<String>> messages;
}
