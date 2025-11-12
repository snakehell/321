package com.icicall.lukoil.superproject.common.web.inventories;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.web.utils.NameHolder;
import lombok.Builder;
import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Value
@Builder
public class InventoryPositionDataDto implements Serializable, DocumentInfo {
    UUID inventoryId;
    String inventoryNumber;
    LocalDate inventoryDate;
    UUID inventoryPositionId;
    String positionNumber;
    NameHolder material;
    String salesContractFullNumber;
    BigDecimal amount;

    @Override
    public String getNumber() {
        return inventoryNumber;
    }

    @Override
    public LocalDate getDate() {
        return inventoryDate;
    }
}
