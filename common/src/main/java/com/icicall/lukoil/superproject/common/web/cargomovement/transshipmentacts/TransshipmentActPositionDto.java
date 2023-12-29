package com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.contracts.ContractPositionDto;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TransshipmentActPositionDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    @Builder.Default
    UUID id = UUID.randomUUID();
    @ToString.Exclude
    TransshipmentActDto transshipmentAct;
    TransshipmentActDto previousTransshipmentAct;
    ShipmentDto shipment;
    String containerNumber;
    ContractDto salesOrder;
    ContractPositionDto salesOrderPosition;
    PlanBatchDto planBatch;
    TankerloadPositionDto tankerloadPosition;
    Boolean routeChangeIndicator;
    AmountDto amount;
    InventoryDto inventorySurplus;
    InventoryPositionDto inventoryPositionSurplus;
    @Builder.Default
    List<AmountDto> additionalAmounts = new ArrayList<>();
    boolean deleted;
}
