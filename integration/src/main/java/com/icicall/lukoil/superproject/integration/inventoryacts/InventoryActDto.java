package com.icicall.lukoil.superproject.integration.inventoryacts;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Collection;

/**
 * Акты инвентаризации (СУПер).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryActDto {
    /**
     * Уникальный идентификатор документа.
     */
    String id;

    /**
     * Номер акта.
     */
    String number;

    /**
     * Дата акта.
     */
    LocalDate date;

    /**
     * Место возникновения (код транспортного узла справочника КССС «Транспортные узлы»).
     */
    String originPointCode;

    /**
     * Позиции акта.
     */
    Collection<InventoryActPositionDto> positions;

    /**
     * Статус передачи документа в S4HANA.
     */
    String docStatus;
}
