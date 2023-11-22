package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.StringJoiner;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransshipmentActPositionEditor {
    final TransshipmentActPositionCopyStrategy copyStrategy;
    final CargoMovementEditor cargoMovementEditor;
    final UomService uomService;
    final ResourceBundle applicationBundle;
    final ResourceBundle messagesBundle;
    final TankerloadService tankerloadService;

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

        updateTankerloadPositions();
    }

    public void save() {
        saveVolumes();

        position.getTransshipmentAct()
                .getPositions()
                .remove(position);

        position.getTransshipmentAct()
                .getPositions()
                .add(position);

        updateTankerAndTransshipmentPoint(position.getTransshipmentAct());

        cargoMovementEditor.countVolumesFromPositions();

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
            volumeTon = null;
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

        updateTankerloadPositions();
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

    private void updateTankerloadPositions() {
        availableTankerloadPositions.clear();

        Integer planBatchId = position.getPlanBatch() != null
                ? position.getPlanBatch().getId()
                : null;

        LocalDate documentDate = position.getTransshipmentAct().getDate();

        TankerloadPositionsSearchCriteria searchCriteria = TankerloadPositionsSearchCriteria.builder()
                .tanker(actTanker)
                .transshipmentPoint(actTransshipmentPoint)
                .planBatchId(planBatchId)
                .material(position.getTransshipmentAct().getMaterial())
                .dateSince(documentDate.minusDays(10))
                .dateTill(documentDate.plusDays(10))
                .cargoType(position.getTransshipmentAct().getCargoType())
                .draft(false)
                .build();

        availableTankerloadPositions.addAll(tankerloadService.getAllTankerloadPositions(searchCriteria));

        if (position.getTankerloadPosition() != null
                && !availableTankerloadPositions.contains(position.getTankerloadPosition())) {
            availableTankerloadPositions.add(position.getTankerloadPosition());
        }

        if (availableTankerloadPositions.size() == 1) {
            position.setTankerloadPosition(availableTankerloadPositions.get(0));
        }
    }

    public String getTankerloadPositionFormattedValue(TankerloadPositionDto position) {
        if (position == null) {
            return null;
        }

        StringJoiner joiner = new StringJoiner(", ");
        joiner.add(MessageFormat.format(applicationBundle.getString("tankerloadLabel"),
                FormatUtils.formatDecimalValue("#,##0.####", position.getNetVolume()),
                DateUtils.getDateFormatter().format(position.getTankerload().getShippingDateSince()),
                DateUtils.getDateFormatter().format(position.getTankerload().getShippingDateTill())));

        if (position.getTankerload() != null && position.getTankerload().getTanker() != null) {
            joiner.add(position.getTankerload().getTanker().getEnglishName());
        }
        if (position.getBillOfLadingPlanNumber() != null) {
            joiner.add(position.getBillOfLadingPlanNumber().toString());
        }
        return joiner.toString();
    }

    private void updateTankerAndTransshipmentPoint(TransshipmentActDto transshipmentAct) {
        List<TankerloadPositionDto> tankerloadPositions = transshipmentAct.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .map(TransshipmentActPositionDto::getTankerloadPosition)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (cargoMovementEditor.isSeaShipment() && !CollectionUtils.isEmpty(tankerloadPositions)) {
            boolean isDependentFieldsChanged = false;
            if (actTransshipmentPoint == null) {
                RouteNodeDto transshipmentPoint = tankerloadPositions.stream()
                        .map(TankerloadPositionDto::getTankerload)
                        .map(TankerloadDto::getDeparturePoint)
                        .findFirst()
                        .orElse(null);
                transshipmentAct.setTransshipmentPoint(transshipmentPoint);
                isDependentFieldsChanged = true;
            }

            if (actTanker == null) {
                TankerDto tanker = tankerloadPositions.stream()
                        .map(TankerloadPositionDto::getTankerload)
                        .map(TankerloadDto::getTanker)
                        .filter(Objects::nonNull)
                        .findFirst()
                        .orElse(null);
                transshipmentAct.setTanker(tanker);
                isDependentFieldsChanged = true;
            }

            if (isDependentFieldsChanged) {
                updateValidationFields(transshipmentAct);
            }
        }
    }

    public void updateValidationFields(TransshipmentActDto transshipmentAct) {
        this.actTransshipmentPoint = transshipmentAct.getTransshipmentPoint();
        this.actTanker = transshipmentAct.getTanker();

        if (position != null) {
            updateTankerloadPositions();
        }
    }
}
