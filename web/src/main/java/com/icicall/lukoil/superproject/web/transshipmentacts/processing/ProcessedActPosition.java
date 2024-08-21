package com.icicall.lukoil.superproject.web.transshipmentacts.processing;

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
public class ProcessedActPosition {
    @EqualsAndHashCode.Exclude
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
}
