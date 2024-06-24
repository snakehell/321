package com.icicall.lukoil.superproject.common.mailings.shippingdocuments;

import lombok.NonNull;
import lombok.Value;

import java.util.Collection;
import java.util.UUID;

/**
 * Данные документа на транспортировку.
 */
@Value
public class ShippingDocumentData {
    /**
     * Производитель, указанный в плановой партии.
     */
    @NonNull
    String planBatchProducer;

    /**
     * Тип уведомления.
     */
    @NonNull
    String notifyType;

    /**
     * Номер.
     */
    String number;

    /**
     * Дата.
     */
    String date;

    /**
     * Загруженные тексты.
     */
    Collection<DocumentText> texts;

    /**
     * Тексты загруженных документов.
     */
    @Value
    public static class DocumentText {
        /**
         * Идентификатор загруженного документа.
         */
        UUID documentHeaderId;

        /**
         * Наименование загруженного документа.
         */
        String name;
    }
}
