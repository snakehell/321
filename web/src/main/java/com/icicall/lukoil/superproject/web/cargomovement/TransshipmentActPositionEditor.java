package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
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
import java.time.YearMonth;
import java.util.Objects;
import java.util.ResourceBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransshipmentActPositionEditor {
    final TransshipmentActPositionCopyStrategy copyStrategy;
    final CargoMovementEditor cargoMovementEditor;
    final UomService uomService;
    final ResourceBundle messagesBundle;

    @Getter
    TransshipmentActPositionDto position;
    @Getter
    @Setter
    BigDecimal volumeTon;
    @Getter
    @Setter
    BigDecimal volumeTonGross;
    @Getter
    @Setter
    BigDecimal volumeTonAstm;
    @Getter
    @Setter
    BigDecimal volumeBarrels;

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
        fillVolumes();
    }

    public void save() {
        saveVolumes();

        position.getTransshipmentAct()
                .getPositions()
                .remove(position);

        position.getTransshipmentAct()
                .getPositions()
                .add(position);

        Ajax.oncomplete("closeTransshipmentActPositionEditor()");
    }

    private void saveVolumes() {
        position.getAdditionalAmounts().clear();

        if (volumeTon != null) {
            UomDto uom = uomService.getByCode(KsssCodeConstants.Uom.TON);
            position.setAmount(AmountDto.builder()
                    .value(volumeTon)
                    .uom(uom)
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

        if (volumeTonAstm != null) {
            UomDto uom = uomService.getByCode(KsssCodeConstants.Uom.TON_ASTM);
            position.getAdditionalAmounts()
                    .add(AmountDto.builder()
                            .value(volumeTonAstm)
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

    private void fillVolumes() {
        if (position.getAmount() != null) {
            volumeTon = position.getAmount().getValue();
        } else {
            volumeTon = BigDecimal.ZERO;
        }
        volumeTonGross = findAmount(KsssCodeConstants.Uom.TON_GROSS, null);
        volumeTonAstm = findAmount(KsssCodeConstants.Uom.TON_ASTM, null);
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

    public YearMonth getShippingPeriod() {
        if (position == null
                || position.getTransshipmentAct() == null
                || position.getTransshipmentAct().getDate() == null) {
            return null;
        }
        return YearMonth.from(position.getTransshipmentAct().getDate());
    }

    public void onPlanBatchChange() {
        if (position.getPlanBatch() != null && position.getTransshipmentAct().getCargoType() == CargoType.OIL) {
            String quantityConversionTable = extractQuantityConversionTable(
                    position.getPlanBatch().getSalesContract());

            if (!canBeUpdatedQuantityConversionTable(quantityConversionTable)) {
                String errorMessage = "forbiddenAddPlanBatchThereIsDifferentConversionTableInContract";
                Toasts.showError(messagesBundle.getString(errorMessage));
                position.setPlanBatch(null);
                return;
            }

            cargoMovementEditor.updateDataWithinOilDensityMassConversionTable(quantityConversionTable);
        }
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
}
