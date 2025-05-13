package com.icicall.lukoil.superproject.integration.inventoryacts;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Списания недостач (СУПер).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShortageAllocationDto {

    /**
     * Номер акта.
     */
    String number;

    /**
     * Дата акта.
     */
    LocalDate date;

    /**
     * Идентификатор танкера.
     */
    String vehicleId;

    /**
     * Номер транспортного средства.
     */
    String vehicleNumber;

    /**
     * Идентификатор названия танкера.
     */
    String vehicleNameId;

    /**
     * Тип транспорта (код способа транспортировки справочника КССС «Способы транспортировки»).
     */
    String transportationTypeCode;

    /**
     * Масса нетто.
     */
    BigDecimal quantityNet;

    /**
     * Единица измерения массы (код единицы измерения справочника КССС «Единицы измерения»).
     */
    String uomCode;
}
