package com.icicall.lukoil.superproject.integration.transportationorders.freightcosts;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;

/**
 * Фрахтовые расходы (СУПер).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FreightCostDto {
    /**
     * Идентификатор плановой партии.
     */
    String planBatchCode;

    /**
     * Номер задания на платеж.
     */
    String paymentAssignmentNumber;

    /**
     * Дата задания на платеж.
     */
    LocalDate paymentAssignmentDate;

    /**
     * Код материала (код продукта справочника КССС «Продукты»).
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
     * Единица измерения (код единицы измерения справочника КССС «Единицы измерения»).
     */
    String uomCode;

    /**
     * Позиции фрахтовых расходов.
     */
    Collection<FreightCostPositionDto> positions;
}
