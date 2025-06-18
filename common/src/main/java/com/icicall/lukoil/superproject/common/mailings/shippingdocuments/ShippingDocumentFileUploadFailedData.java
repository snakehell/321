package com.icicall.lukoil.superproject.common.mailings.shippingdocuments;

import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import lombok.Builder;
import lombok.NonNull;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.Collection;

/**
 * Данные файла документа на транспортировку, обработанного с ошибками.
 */
@Value
@Builder
public class ShippingDocumentFileUploadFailedData {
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
    Collection<Message> messages;

    /**
     * Тексты загруженных документов.
     */
    @Value
    public static class Message {
        UploadResult.Category category;
        String field;
        String object;
    }
}
