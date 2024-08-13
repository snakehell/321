package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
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
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActChooserDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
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
import java.time.LocalDate;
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
    final UomService uomService;
    final ResourceBundle messagesBundle;
    final TankerloadService tankerloadService;
    final InventoryService inventoryService;
    final TransshipmentActService service;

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

    RouteNodeDto actTransshipmentPoint;
    TankerDto actTanker;

    @Getter
    boolean opened;

    public void close() {
        opened = false;
    }

    public void open() {
        opened = true;
    }

    public void prepare(@NonNull TransshipmentActPositionDto position) {
        this.position = copyStrategy.copy(position);
        this.actTransshipmentPoint = position.getTransshipmentAct().getTransshipmentPoint();
        this.actTanker = position.getTransshipmentAct().getTanker();

        fillVolumes();
        fillSurplusData();
        fillPreviousTransshipmentAct();

        if (cargoMovementEditor.isSeaShipment()) {
            if (isNewPosition() && position.getTransshipmentAct().getCargoType() == CargoType.OIL_PRODUCT) {
                updateTankerloadPositions();
            } else {
                fillAvailableTankerloadPositions();
            }
        }
    }

    public void save() {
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

    private void saveVolumes() {
        position.getAdditionalAmounts().clear();

        if (volumeTon != null) {
            position.setAmount(AmountDto.builder()
                    .value(volumeTon)
                    .uom(volumeTonUom)
                    .build());
        }

        if (volumeTonGross != null) {
            UomDto uom = uomService.getByCode(KsssCodeConstants.Uom.TON_GROSS);
            position.getAdditionalAmounts()
                    .add(AmountDto.builder()
                            .value(volumeTonGross)
                            .uom(uom)
                            .build());
        }

        if (volumeTonGost != null) {
            UomDto uom = uomService.getByCode(KsssCodeConstants.Uom.TON);
            position.getAdditionalAmounts()
                    .add(AmountDto.builder()
                            .value(volumeTonGost)
                            .uom(uom)
                            .build());
        }

        if (volumeBarrels != null) {
            UomDto uom = uomService.getByCode(KsssCodeConstants.Uom.BARREL);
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
        volumeTonGross = findAmount(KsssCodeConstants.Uom.TON_GROSS, null);
        volumeTonGost = findAmount(KsssCodeConstants.Uom.TON, null);
        volumeBarrels = findAmount(KsssCodeConstants.Uom.BARREL, null);
    }

    private BigDecimal findAmount(String uomCode, BigDecimal defaultValue) {
        return position.getAdditionalAmounts()
                .stream()
                .filter(amount -> Objects.equals(uomCode, amount.getUom().getCode()))
                .findFirst()
                .map(AmountDto::getValue)
                .orElse(defaultValue);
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

        //TODO: check all tankerload positions update calls when rewriting cargo movement editor.
        if (cargoMovementEditor.isSeaShipment()) {
            updateTankerloadPositions();
        }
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

    public void updateTankerloadPositions() {
        fillAvailableTankerloadPositions();

        if (availableTankerloadPositions.size() == 1) {
            position.setTankerloadPosition(availableTankerloadPositions.get(0));
            return;
        }

        if (!availableTankerloadPositions.contains(position.getTankerloadPosition())) {
            position.setTankerloadPosition(null);
        }
    }

    private void fillAvailableTankerloadPositions() {
        availableTankerloadPositions.clear();

        if (!cargoMovementEditor.isTankerloadsFieldsNotRequired()) {
            Integer planBatchId = extractField(position.getPlanBatch(), PlanBatchDto::getId);
            LocalDate documentDate = position.getTransshipmentAct().getDate();

            TankerloadPositionsSearchCriteria searchCriteria = TankerloadPositionsSearchCriteria.builder()
                    .tanker(actTanker)
                    .transshipmentPoint(actTransshipmentPoint)
                    .planBatchId(planBatchId)
                    .material(position.getTransshipmentAct().getMaterial())
                    .date(documentDate)
                    .cargoType(position.getTransshipmentAct().getCargoType())
                    .draft(false)
                    .readinessStatus(ReadinessStatus.COMPLETE)
                    .build();

            availableTankerloadPositions.addAll(tankerloadService.getAllTankerloadPositions(searchCriteria));
        }

        if (availableTankerloadPositions.isEmpty()) {
            position.setTankerloadPosition(null);
        }
    }

    public void updateValidationFields(TransshipmentActDto transshipmentAct) {
        this.actTransshipmentPoint = transshipmentAct.getTransshipmentPoint();
        this.actTanker = transshipmentAct.getTanker();

        if (position != null && opened && cargoMovementEditor.isSeaShipment()) {
            fillAvailableTankerloadPositions();
        }
    }

    public boolean tankerloadPositionRequired() {
        return !position.getTransshipmentAct().getActType().isOutside()
                && position.getTransshipmentAct().isApproved()
                && !cargoMovementEditor.isTankerloadsFieldsNotRequired();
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
