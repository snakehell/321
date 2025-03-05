package com.icicall.lukoil.superproject.common.transshipmentactpositions;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.common.web.inventories.ShortageAllocationDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PositionRemainsCalculationGroup {
    @EqualsAndHashCode.Include
    UUID shipmentId;
    @EqualsAndHashCode.Include
    UUID previousActId;
    @EqualsAndHashCode.Include
    UUID inventoryPositionId;

    List<TransshipmentActPositionDto> currentPositions = new ArrayList<>();
    List<TransshipmentActPositionDto> nextPositions = new ArrayList<>();
    List<ShortageAllocationDto> shortageAllocations = new ArrayList<>();

    public PositionRemainsCalculationGroup(TransshipmentActPositionDto position) {
        this.shipmentId = extractField(position.getShipment(), ShipmentDto::getId);
        this.previousActId = extractField(position.getPreviousTransshipmentAct(), TransshipmentActDto::getId);
        this.inventoryPositionId =
                extractField(position.getInventoryPositionSurplus(), InventoryPositionDto::getId);
    }

    public Optional<BigDecimal> getShippedVolume() {
        return Stream.concat(getPositionVolumesStream(), getShortageAllocationVolumesStream())
                .reduce(BigDecimal::add);
    }

    private Stream<BigDecimal> getPositionVolumesStream() {
        return this.nextPositions
                .stream()
                .map(p -> p.getAmount().getValue());
    }

    private Stream<BigDecimal> getShortageAllocationVolumesStream() {
        return this.shortageAllocations
                .stream()
                .map(ShortageAllocationDto::getValue);
    }
}
