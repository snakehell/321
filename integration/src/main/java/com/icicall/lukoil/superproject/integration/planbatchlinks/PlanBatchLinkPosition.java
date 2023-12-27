package com.icicall.lukoil.superproject.integration.planbatchlinks;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Позиция связей плановых партий.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlanBatchLinkPosition {
    /**
     * Уникальный номер плановой партии.
     */
    String planBatchNumber;

    /**
     * Количество.
     */
    BigDecimal quantityNet;

    /**
     * Единица измерения (код единицы измерения справочника КССС «Единицы измерения»).
     */
    String uomCode;
}
