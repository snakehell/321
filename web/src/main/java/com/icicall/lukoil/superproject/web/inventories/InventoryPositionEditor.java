package com.icicall.lukoil.superproject.web.inventories;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.utils.UomUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.common.web.inventories.ShortageAllocationDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActPositionDataDto;
import com.icicall.lukoil.superproject.web.shipmentconditions.ShipmentConditions;
import com.icicall.lukoil.superproject.web.transshipmentacttypes.TransshipmentActTypes;
import com.icicall.lukoil.superproject.web.uoms.Uoms;
import com.icicall.lukoil.superproject.web.utils.AmountUtils;
import com.icicall.lukoil.superproject.web.validation.ValidationResult;
import com.icicall.lukoil.superproject.web.validation.ValidationResultHandler;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoryPositionEditor {
    final InventoryPositionCopyStrategy copyStrategy;
    final ShortageAllocationCopyStrategy shortageAllocationCopyStrategy;
    final Uoms uoms;
    final TransshipmentActService service;
    final TransshipmentActTypes transshipmentActTypes;
    final ShipmentConditions shipmentConditions;
    final ValidationResultHandler validationResultHandler;

    @Getter
    List<TransshipmentActPositionDataDto> selectedPositions = new ArrayList<>();

    @Getter
    List<ShortageAllocationDto> shortageAllocations = new ArrayList<>();

    @Getter
    InventoryPositionDto position;

    @Getter
    @Setter
    BigDecimal quantityTon;

    @Getter
    boolean opened;

    @Getter
    boolean readOnly;

    public void close() {
        opened = false;
    }

    public void open() {
        opened = true;
    }

    public void prepare(@NonNull InventoryPositionDto position, boolean inventoryApproved) {
        this.position = copyStrategy.copy(position);
        quantityTon = AmountUtils.getVolumeByUomKsssCode(position.getAmount(), KsssCodeConstants.Uom.TON);
        readOnly = inventoryApproved || position.isDeleted();

        fillShortageAllocations();
    }

    private void fillShortageAllocations() {
        shortageAllocations.clear();

        position.getShortageAllocations()
                .stream()
                .map(shortageAllocationCopyStrategy::copy)
                .sorted(getShortageAllocationsComparator())
                .forEach(shortageAllocations::add);
    }

    public void save() {
        var validationResult = validate();
        validationResultHandler.handle(validationResult);

        if (validationResult.isFailure()) {
            return;
        }

        saveQuantityTon();
        saveShortageAllocations();

        position.getInventory()
                .getPositions()
                .remove(position);

        position.getInventory()
                .getPositions()
                .add(position);

        position.getInventory()
                .sortPositions();

        Ajax.oncomplete("closeInventoryPositionEditor()");
    }

    private ValidationResult validate() {
        if (position.isShortage()
                && getTotalAllocated().compareTo(quantityTon) != 0) {

            return ValidationResult.buildFailureValidationResult("allocatedMassNotMatchToInventoryQuantity");
        }

        return ValidationResult.buildSuccessValidationResult();
    }

    public void onShortageSignChange() {
        if (!position.isShortage()) {
            shortageAllocations.clear();
        }
    }

    public LocalDate getShortageSinceDate() {
        return position.getInventory().getDate().minusMonths(1).with(TemporalAdjusters.firstDayOfMonth());
    }

    public LocalDate getShortageTillDate() {
        return position.getInventory().getDate().minusMonths(1).with(TemporalAdjusters.lastDayOfMonth());
    }

    public List<TransshipmentActTypeDto> getShortageActTypes() {
        return transshipmentActTypes.getValuesByActionType(ActionType.RECEIPT);
    }

    public ShipmentConditionDto getShortageShipmentCondition() {
        return shipmentConditions.getByCode(KsssCodeConstants.ShipmentCondition.RAILWAY);
    }

    public BigDecimal getPositionVolume(TransshipmentActPositionDto position) {
        if (position.getAmount() == null) {
            return null;
        }
        return position.getAmount()
                .getValue()
                .multiply(UomUtils.getConversionRate(position.getAmount().getUom().getCode(),
                        KsssCodeConstants.Uom.TON));
    }

    public BigDecimal getTotalAllocated() {
        return shortageAllocations.stream()
                .map(ShortageAllocationDto::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Comparator<ShortageAllocationDto> getShortageAllocationsComparator() {
        return Comparator.<ShortageAllocationDto, LocalDate>comparing(
                sh -> sh.getTransshipmentActPosition().getTransshipmentAct().getDate())
                .thenComparing(sh -> sh.getTransshipmentActPosition().getTransshipmentAct().getNumber())
                .thenComparing(sh -> extractField(sh.getTransshipmentActPosition().getShipment(),
                        ShipmentDto::getShipmentDate), nullsLast(naturalOrder()))
                .thenComparing(sh -> extractField(sh.getTransshipmentActPosition().getShipment(),
                        ShipmentDto::getWaybillNumber), nullsLast(naturalOrder()))
                .thenComparing(sh -> extractField(sh.getTransshipmentActPosition().getShipment(),
                        ShipmentDto::getVehicleNumber), nullsLast(naturalOrder()));
    }

    private void saveQuantityTon() {
        if (quantityTon != null) {
            AmountDto amount = AmountDto.builder()
                    .value(quantityTon)
                    .uom(uoms.getByCode(KsssCodeConstants.Uom.TON))
                    .build();

            position.setAmount(amount);
        }
    }

    private void saveShortageAllocations() {
        position.getShortageAllocations().clear();
        position.getShortageAllocations().addAll(shortageAllocations);
    }

    public void processSelectedPositions() {
        Set<UUID> positionIds = selectedPositions.stream()
                .map(TransshipmentActPositionDataDto::getId)
                .collect(Collectors.toSet());

        Map<UUID, TransshipmentActPositionDto> storedPositions = service.getPositionsForShortages(positionIds)
                .stream()
                .collect(Collectors.toMap(TransshipmentActPositionDto::getId, Function.identity()));

        selectedPositions.stream()
                .map(p -> {
                    BigDecimal value = p.getDeviationOrRemainder() != null
                            ? p.getDeviationOrRemainder()
                            : p.getValue();

                    return ShortageAllocationDto.builder()
                            .id(UUID.randomUUID())
                            .transshipmentActPosition(storedPositions.get(p.getId()))
                            .value(value)
                            .build();
                })
                .forEach(shortageAllocations::add);

        selectedPositions.clear();
    }
}
