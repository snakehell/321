package com.icicall.lukoil.superproject.common.mailings.shippingdocuments;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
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
     * Производитель, указанный в плановой партии (код КССС).
     */
    @Deprecated
    @NonNull
    String planBatchProducer;

    /**
     * ID производителя, указанного в плановой партии.
     */
    UUID producerId;

    /**
     * ID района сбыта, указанного в плановой партии.
     */
    UUID salesPlaceId;

    /**
     * Тип груза, указанный в плановой партии.
     */
    @NonNull
    CargoType cargoType;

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
