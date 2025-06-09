package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.utils.PlanBatchTypeUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDataDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActChooserDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.shipmentconditions.ShipmentConditions;
import com.icicall.lukoil.superproject.web.uoms.Uoms;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import com.icicall.lukoil.superproject.web.validation.ValidationResult;
import com.icicall.lukoil.superproject.web.validation.ValidationResultHandler;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Consumer;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransshipmentActPositionEditor {
    final TransshipmentActPositionCopyStrategy copyStrategy;
    final CargoMovementEditor cargoMovementEditor;
    final Uoms uoms;
    final ResourceBundle messagesBundle;
    final TankerloadService tankerloadService;
    final InventoryService inventoryService;
    final TransshipmentActService service;
    final ValidationResultHandler validationResultHandler;
    final ShipmentConditions shipmentConditions;

    @Getter
    TransshipmentActPositionDto position;
    @Getter
    @Setter
    BigDecimal volumeTon;
    @Getter
    @Setter
    UomDto volumeTonUom;
    @Getter
    @Setter
    BigDecimal volumeTonGross;
    @Getter
    @Setter
    BigDecimal volumeTonGost;
    @Getter
    @Setter
    BigDecimal volumeBarrels;
    @Getter
    @Setter
    InventoryPositionDataDto surplusData;
    @Getter
    @Setter
    TransshipmentActChooserDto previousTransshipmentAct;

    @Getter
    List<TankerloadPositionDto> availableTankerloadPositions = new ArrayList<>();

    @Getter
    boolean opened;

    /**
     * Поле содержащее невалидное значение позиции номинации на момент открытия редактора.
     */
    TankerloadPositionDto oldTankerloadPosition;

    public void close() {
        opened = false;
    }

    public void open() {
        opened = true;
    }

    public void prepare(@NonNull TransshipmentActPositionDto position) {
        this.position = copyStrategy.copy(position);

        fillVolumes();
        fillSurplusData();
        fillPreviousTransshipmentAct();
        fillTankerloadPosition();
    }

    public void save() {
        var validationResult = validate();
        validationResultHandler.handle(validationResult);

        if (validationResult.isFailure()) {
            return;
        }

        saveVolumes();

        position.getTransshipmentAct()
                .getPositions()
                .remove(position);

        position.getTransshipmentAct()
                .getPositions()
                .add(position);

        Optional.ofNullable(previousTransshipmentAct)
                .ifPresentOrElse(pta -> position.setPreviousTransshipmentAct(service.get(pta.getId())),
                        () -> position.setPreviousTransshipmentAct(null));

        cargoMovementEditor.updateActFields();

        Ajax.oncomplete("closeTransshipmentActPositionEditor()");
    }

    private ValidationResult validate() {
        boolean massGrossLighterThanMassNet = position.getTransshipmentAct().getCargoType() == CargoType.OIL
                && volumeTonGross != null
                && volumeTonGross.compareTo(volumeTon) < 0;

        if (massGrossLighterThanMassNet) {
            return ValidationResult.buildFailureValidationResult("massGrossIsLighterThanNetMass");
        }

        return ValidationResult.buildSuccessValidationResult();
    }

    private void saveVolumes() {
        position.getAdditionalAmounts().clear();

        if (volumeTon != null) {
            position.setAmount(AmountDto.builder()
                    .value(volumeTon)
                    .uom(volumeTonUom)
                    .build());
        }

        if (volumeTonGross != null) {
            UomDto uom = uoms.getByCode(KsssCodeConstants.Uom.TON_GROSS);
            position.getAdditionalAmounts()
                    .add(AmountDto.builder()
                            .value(volumeTonGross)
                            .uom(uom)
                            .build());
        }

        if (volumeTonGost != null) {
            UomDto uom = uoms.getByCode(KsssCodeConstants.Uom.TON);
            position.getAdditionalAmounts()
                    .add(AmountDto.builder()
                            .value(volumeTonGost)
                            .uom(uom)
                            .build());
        }

        if (volumeBarrels != null) {
            UomDto uom = uoms.getByCode(KsssCodeConstants.Uom.BARREL);
            position.getAdditionalAmounts()
                    .add(AmountDto.builder()
                            .value(volumeBarrels)
                            .uom(uom)
                            .build());
        }
    }

    private boolean isNewPosition() {
        return !position.getTransshipmentAct().getPositions().contains(position);
    }

    public boolean isVolumeTonUomGost() {
        return volumeTonUom != null && KsssCodeConstants.Uom.TON.equals(volumeTonUom.getCode());
    }

    public void onVolumeTonChange() {
        if (KsssCodeConstants.Uom.TON.equals(volumeTonUom.getCode())) {
            volumeTonGost = volumeTon;
        }
    }

    private void fillVolumes() {
        if (position.getAmount() != null) {
            volumeTon = position.getAmount().getValue();
            volumeTonUom = position.getAmount().getUom();
        } else {
            volumeTon = null;
            volumeTonUom = cargoMovementEditor.getVolumeTonUom();
        }
        volumeTonGross = findAmount(KsssCodeConstants.Uom.TON_GROSS);
        volumeTonGost = findAmount(KsssCodeConstants.Uom.TON);
        volumeBarrels = findAmount(KsssCodeConstants.Uom.BARREL);
    }

    private BigDecimal findAmount(String uomCode) {
        return position.getAdditionalAmounts()
                .stream()
                .filter(amount -> Objects.equals(uomCode, amount.getUom().getCode()))
                .findFirst()
                .map(AmountDto::getValue)
                .orElse(null);
    }

    public boolean isNeedToRequiredVolumeTonGost() {
        return cargoMovementEditor.isSeaShipment()
                && position.getTransshipmentAct().getCargoType() == CargoType.OIL
                && cargoMovementEditor.getTransshipmentAct().isApproved()
                && PlanBatchTypeUtils.isCommissionOilWithTransportationBySea(position.getPlanBatch());
    }

    private void fillSurplusData() {
        if (position.getInventoryPositionSurplus() == null) {
            surplusData = null;
            return;
        }

        var inventory = position.getInventorySurplus();

        surplusData = InventoryPositionDataDto.builder()
                .inventoryNumber(inventory.getNumber())
                .inventoryDate(inventory.getDate())
                .positionNumber(position.getInventoryPositionSurplus().getNumber())
                .build();
    }

    private void fillPreviousTransshipmentAct() {
        val positionPrevAct = position.getPreviousTransshipmentAct();

        if (positionPrevAct == null) {
            previousTransshipmentAct = null;
            return;
        }

        previousTransshipmentAct = TransshipmentActChooserDto.builder()
                .id(positionPrevAct.getId())
                .number(positionPrevAct.getNumber())
                .date(positionPrevAct.getDate())
                .build();
    }

    public void onSurplusDataChange() {
        if (surplusData == null) {
            position.setInventorySurplus(null);
            position.setInventoryPositionSurplus(null);
            return;
        }

        InventoryDto inventorySurplus = inventoryService.get(surplusData.getInventoryId());
        position.setInventorySurplus(inventorySurplus);

        var positionSurplus = inventorySurplus.getPositions()
                .stream()
                .filter(pos -> Objects.equals(surplusData.getInventoryPositionId(), pos.getId()))
                .findFirst()
                .orElse(null);
        position.setInventoryPositionSurplus(positionSurplus);
    }

    public void onPlanBatchChange() {
        if (position.getPlanBatch() != null && position.getTransshipmentAct().getCargoType() == CargoType.OIL) {
            String quantityConversionTable = extractQuantityConversionTable(
                    position.getPlanBatch().getSalesContract());

            if (!canBeUpdatedQuantityConversionTable(quantityConversionTable)) {
                String errorMessage = "forbiddenAddPlanBatchThereIsDifferentConversionTableInContract";
                ToastAssistant.showError(messagesBundle.getString(errorMessage));
                position.setPlanBatch(null);
                return;
            }

            cargoMovementEditor.updateDataWithinOilDensityMassConversionTable(quantityConversionTable);

            if (isCommissionOilWithoutTransportationBySea()) {
                previousTransshipmentAct = null;
            }
        }

        updateTankerloadPosition();
    }

    public boolean isCommissionOilWithoutTransportationBySea() {
        return PlanBatchTypeUtils.isCommissionOilWithoutTransportationBySea(position.getPlanBatch());
    }

    private boolean canBeUpdatedQuantityConversionTable(String quantityConversionTable) {
        if (cargoMovementEditor.getConversionTableNumber() == null) {
            return true;
        }

        return !StringUtils.isBlank(quantityConversionTable)
                && cargoMovementEditor.getConversionTableNumber().equals(quantityConversionTable);
    }

    private String extractQuantityConversionTable(ContractDto salesContract) {
        if (salesContract == null || StringUtils.isBlank(salesContract.getQuantityConversionTable())) {
            return null;
        }

        return salesContract.getQuantityConversionTable();
    }

    private void fillTankerloadPosition() {
        oldTankerloadPosition = null;

        if (!cargoMovementEditor.isSeaShipment()) {
            availableTankerloadPositions.clear();
        } else if (isNewPosition() && position.getTransshipmentAct().getCargoType() == CargoType.OIL_PRODUCT) {
            updateTankerloadPosition();
        } else {
            fillAvailableTankerloadPositions();

            TankerloadPositionDto savedTankerloadPosition = position.getTankerloadPosition();
            if (savedTankerloadPosition != null && !availableTankerloadPositions.contains(savedTankerloadPosition)) {
                availableTankerloadPositions.add(savedTankerloadPosition);
                oldTankerloadPosition = savedTankerloadPosition;
                ToastAssistant.showInfo(messagesBundle.getString("tankerloadPositionDataWasChanged"));
            }
        }
    }

    public void updateTankerloadPosition() {
        fillAvailableTankerloadPositions();
        oldTankerloadPosition = null;

        if (availableTankerloadPositions.size() == 1) {
            position.setTankerloadPosition(availableTankerloadPositions.get(0));
        } else if (!availableTankerloadPositions.contains(position.getTankerloadPosition())) {
            position.setTankerloadPosition(null);
        }
    }

    public void updateTankerloadPositionWithoutSubstitution() {
        fillAvailableTankerloadPositions();
        oldTankerloadPosition = null;

        if (availableTankerloadPositions.isEmpty()) {
            position.setTankerloadPosition(null);
        }
    }

    private void fillAvailableTankerloadPositions() {
        availableTankerloadPositions.clear();

        TransshipmentActDto act = position.getTransshipmentAct();
        if (act.getCargoType() == CargoType.OIL && cargoMovementEditor.isSeaShipment()
                || cargoMovementEditor.isOilProductWithEnabledTankerloadSearch()) {

            Integer planBatchId = extractField(position.getPlanBatch(), PlanBatchDto::getId);

            TankerloadPositionsSearchCriteria searchCriteria = TankerloadPositionsSearchCriteria.builder()
                    .tankerId(extractField(act.getTanker(), TankerDto::getId))
                    .transshipmentPointId(extractField(act.getTransshipmentPoint(), RouteNodeDto::getId))
                    .planBatchId(planBatchId)
                    .materialId(extractField(act.getMaterial(), MaterialTechnicalResourceNodeDto::getId))
                    .date(act.getDate())
                    .cargoType(act.getCargoType())
                    .draft(false)
                    .readinessStatus(ReadinessStatus.COMPLETE)
                    .onlyActive(true)
                    .shipmentConditionId(act.getShipmentCondition().getId())
                    .build();

            availableTankerloadPositions.addAll(tankerloadService.getAllTankerloadPositions(searchCriteria));
        }
    }

    public boolean isTankerloadPositionUnavailable(TankerloadPositionDto tankerloadPosition) {
        return Objects.equals(tankerloadPosition, oldTankerloadPosition);
    }

    public boolean isTankerloadPositionRequired() {
        TransshipmentActDto act = position.getTransshipmentAct();

        return !act.getActType().isOutside()
                && act.isApproved()
                && cargoMovementEditor.isOilProductWithEnabledTankerloadSearch();
    }

    public void resetPositionField(Consumer<TransshipmentActPositionDto> setter) {
        setter.accept(this.position);
    }

    public void onPrimaryPositionChange() {
        if (position.getTransshipmentAct().hasPrimaryPosition(position)) {
            position.setPrimaryPosition(false);
            ToastAssistant.showError(messagesBundle.getString("primaryPositionIsAlreadyPresentAmongOtherPositions"));
        }
    }
}
