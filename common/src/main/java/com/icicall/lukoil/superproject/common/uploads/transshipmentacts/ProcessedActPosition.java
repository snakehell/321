package com.icicall.lukoil.superproject.common.uploads.transshipmentacts;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Value
@Builder
@EqualsAndHashCode
public class ProcessedActPosition implements DocumentInfo {
    UUID id;
    ShipmentDto shipment;
    String containerNumber;
    PlanBatchDto planBatch;
    TankerloadPositionDto tankerloadPosition;
    InventoryPositionDto inventoryPositionSurplus;
    BigDecimal value;
    String customsCargoDeclaration;
    String previousActNumber;
    LocalDate previousActDate;
    ProcessedAct act;

    @Override
    public String getNumber() {
        return getPreviousActNumber();
    }

    @Override
    public LocalDate getDate() {
        return getPreviousActDate();
    }
}
