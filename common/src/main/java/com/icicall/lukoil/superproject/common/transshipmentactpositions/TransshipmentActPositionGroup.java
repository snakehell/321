package com.icicall.lukoil.superproject.common.transshipmentactpositions;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActPositionGroup {
    Integer planBatchId;
    UUID shipmentId;
    String containerNumber;
    UUID previousActId;
    UUID inventoryPositionId;
    String customsCargoDeclaration;

    public TransshipmentActPositionGroup(TransshipmentActPositionDto position) {
        this.planBatchId = extractField(position.getPlanBatch(), PlanBatchDto::getId);
        this.shipmentId = extractField(position.getShipment(), ShipmentDto::getId);
        this.containerNumber = position.getContainerNumber();
        this.previousActId = extractField(position.getPreviousTransshipmentAct(), TransshipmentActDto::getId);
        this.inventoryPositionId =
                extractField(position.getInventoryPositionSurplus(), InventoryPositionDto::getId);
        this.customsCargoDeclaration = position.getCustomsCargoDeclaration();
    }
}
