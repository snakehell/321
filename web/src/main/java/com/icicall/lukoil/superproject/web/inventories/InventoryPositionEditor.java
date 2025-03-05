package com.icicall.lukoil.superproject.web.inventories;

import com.icicall.lukoil.superproject.application.uoms.UomService;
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
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.web.shipmentconditions.ShipmentConditions;
import com.icicall.lukoil.superproject.web.transshipmentacttypes.TransshipmentActTypes;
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
import java.util.Comparator;
import java.util.List;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoryPositionEditor {
    final InventoryPositionCopyStrategy copyStrategy;
    final UomService uomService;
    final TransshipmentActTypes transshipmentActTypes;
    final ShipmentConditions shipmentConditions;
    final ValidationResultHandler validationResultHandler;

    @Getter
    InventoryPositionDto position;

    @Getter
    @Setter
    BigDecimal quantityTon;

    @Getter
    boolean opened;

    public void close() {
        opened = false;
    }

    public void open() {
        opened = true;
    }

    public void prepare(@NonNull InventoryPositionDto position) {
        this.position = copyStrategy.copy(position);
        quantityTon = AmountUtils.getVolumeByUomKsssCode(position.getAmount(), KsssCodeConstants.Uom.TON);

        this.position.getShortageAllocations()
                .sort(getShortageAllocationsComparator());
    }

    public void save() {
        var validationResult = validate();
        validationResultHandler.handle(validationResult);

        if (validationResult.isFailure()) {
            return;
        }

        saveQuantityTon();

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
            position.getShortageAllocations().clear();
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
        return position.getShortageAllocations()
                .stream()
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
            UomDto uom = uomService.getByCode(KsssCodeConstants.Uom.TON);
            AmountDto amount = AmountDto.builder()
                    .value(quantityTon)
                    .uom(uom)
                    .build();

            position.setAmount(amount);
        }
    }
}
