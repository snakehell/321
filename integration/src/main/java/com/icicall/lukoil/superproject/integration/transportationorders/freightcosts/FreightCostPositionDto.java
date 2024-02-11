package com.icicall.lukoil.superproject.integration.transportationorders.freightcosts;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Позиции фрахтовых расходов (СУПер).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FreightCostPositionDto {
    /**
     * Уникальный идентификатор позиции документа.
     */
    String paymentAssignmentId;

    /**
     * Приём на УМН.
     */
    BigDecimal quantityIn;

    /**
     * Сдача на УМН.
     */
    BigDecimal quantityOut;

    /**
     * Тариф на тонну/км для УМН.
     */
    BigDecimal tariff;

    /**
     * Сумма по тарифу для УМН (без НДС).
     */
    BigDecimal paymentSum;

    /**
     * Сумма НДС для УМН.
     */
    BigDecimal vat;

    /**
     * Ставка НДС (%).
     */
    Integer vatRate;

    /**
     * Признак удаления (X - удалено, пусто - не удалено).
     */
    Boolean deleted;
}
