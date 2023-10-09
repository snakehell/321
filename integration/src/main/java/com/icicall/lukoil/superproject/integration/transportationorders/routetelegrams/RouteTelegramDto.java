package com.icicall.lukoil.superproject.integration.transportationorders.routetelegrams;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Маршрутные поручения (СУПер).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RouteTelegramDto {
    /**
     *  ID маршрутного поручения на стороне СУПер.
     */
    String id;

    /**
     * Номер маршрутного поручения.
     */
    String number;

    /**
     * Дата маршрутного поручения.
     */
    LocalDate date;

    /**
     * Номер заменяемого маршрутного поручения.
     */
    String changeNumber;

    /**
     * Дата заменяемого маршрутного поручения.
     */
    LocalDate changeDate;

    /**
     * Номер задания на платёж.
     */
    String paymentAssignmentNumber;

    /**
     * Дата задания на платёж.
     */
    LocalDate paymentAssignmentDate;

    /**
     * Плановая партия из СУПер-Т.
     */
    String planBatchNumber;

    /**
     * Материал.
     */
    String materialCode;

    /**
     * Количество в конце трубы (сдача).
     */
    BigDecimal quantityOut;

    /**
     * Количество в начале трубы (прием).
     */
    BigDecimal quantityIn;

    /**
     * Перешедший объём.
     */
    BigDecimal quantityOver;

    /**
     * Единица измерения.
     */
    String uomCode;

    /**
     * Узел места отправки.
     */
    String departurePointCode;

    /**
     * Узел места назначения.
     */
    String destinationPointCode;

    /**
     * Период транспортировки (последнее число месяца).
     */
    LocalDate shippingPeriod;

    /**
     * Признак удаления (X - удалено, пусто - не удалено).
     */
    Boolean deleted;

    /**
     * Внутренний номер номинации.
     */
    String innerNominationNumber;
}
