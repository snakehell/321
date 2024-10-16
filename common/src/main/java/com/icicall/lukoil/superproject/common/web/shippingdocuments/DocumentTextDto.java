package com.icicall.lukoil.superproject.common.web.shippingdocuments;

import lombok.Value;

import java.time.LocalDate;
import java.util.UUID;

@Value
public class DocumentTextDto {
    Type type;
    String name;
    UUID documentHeaderId;
    LocalDate createDate;
    LocalDate modifiedDate;

    public enum Type {
        /**
         * Задание на платеж.
         */
        PAYMENT_ASSIGNMENT,
        /**
         * Маршрутное поручение.
         */
        ROUTE_TELEGRAM,
        /**
         * Закрытие/корректировка маршрутного поручения.
         */
        ROUTE_TELEGRAM_CORRECTION,
        /**
         * Удаление заказа.
         */
        ORDER_REMOVAL,
        /**
         * Удаление задания на платеж.
         */
        PAYMENT_ASSIGNMENT_REMOVAL
    }
}
