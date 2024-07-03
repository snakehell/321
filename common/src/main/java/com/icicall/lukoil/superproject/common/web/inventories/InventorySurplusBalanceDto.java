package com.icicall.lukoil.superproject.common.web.inventories;

import lombok.Value;

import java.math.BigDecimal;

/**
 * Соответствие позиции излишка с ее остатком.
 */
@Value
public class InventorySurplusBalanceDto {
    InventoryPositionDataDto surplusData;
    BigDecimal balance;
}
