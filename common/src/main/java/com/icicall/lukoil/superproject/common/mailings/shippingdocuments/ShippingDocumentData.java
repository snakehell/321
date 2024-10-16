package com.icicall.lukoil.superproject.common.mailings.shippingdocuments;

import lombok.Builder;
import lombok.NonNull;
import lombok.Value;

import java.util.Collection;
import java.util.UUID;

/**
 * Данные документа на транспортировку.
 */
@Value
@Builder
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
     * Описание (для удаления).
     */
    //TODO: refactor
    String description;

    /**
     * Загруженные тексты.
     */
    Collection<DocumentText> files;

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
