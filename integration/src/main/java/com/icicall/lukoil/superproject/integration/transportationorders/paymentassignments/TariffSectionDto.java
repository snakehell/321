package com.icicall.lukoil.superproject.integration.transportationorders.paymentassignments;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Тарифные участки для позиций задания на платеж (СУПер).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TariffSectionDto {
    /**
     * Идентификатор тарифного участка (код тарифного участка справочника Транснефти «Тарифные участки маршрута»).
     */
    String code;

    /**
     * Номер последовательности тарифного участка.
     */
    String sequence;
}
