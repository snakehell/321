package com.icicall.lukoil.superproject.common.web.shippingdocuments;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.UUID;

@Value
@Builder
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
         * Изменение тарифов.
         */
        PAYMENT_ASSIGNMENT_TARIFF_CHANGES,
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
