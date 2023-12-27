package com.icicall.lukoil.superproject.common.web.inventories;

import lombok.Builder;
import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Value
@Builder
public class InventoryPositionDataDto implements Serializable {
    UUID inventoryId;
    String inventoryNumber;
    LocalDate inventoryDate;
    UUID inventoryPositionId;
    String positionNumber;
    String materialName;
    String salesContractFullNumber;
    BigDecimal amount;
}
