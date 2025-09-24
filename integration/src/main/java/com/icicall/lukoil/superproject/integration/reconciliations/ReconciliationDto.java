package com.icicall.lukoil.superproject.integration.reconciliations;

import com.icicall.lukoil.superproject.integration.inventoryacts.InventoryActDto;
import com.icicall.lukoil.superproject.integration.transshipmentacts.out.TransshipmentActDto;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * Сверка данных актов (СУПер).
 */
@Data
@AllArgsConstructor
public class ReconciliationDto {
    /**
     * Акты слива, отгрузки и перевалки (СУПер).
     */
    List<TransshipmentActDto> transshipmentActs;

    /**
     * Акты инвентаризации (СУПер).
     */
    List<InventoryActDto> inventoryActs;
}
