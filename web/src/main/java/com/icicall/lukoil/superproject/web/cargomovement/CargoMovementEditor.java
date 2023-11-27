package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.application.oildensitymassconversiontables.OilDensityMassConversionTableService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom;
import com.icicall.lukoil.superproject.common.utils.UomUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.OilQualityIndicator;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.VolumeWeightRecalculationParamDto;
import com.icicall.lukoil.superproject.common.web.oildensitymassconversiontables.OilDensityMassConversionTablePositionDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.common.web.utils.ObjectUtils;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Faces;
import org.omnifaces.util.Messages;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoMovementEditor implements EditorController<TransshipmentActDto> {
    final TransshipmentActService transshipmentActService;
    final UomService uomService;
    final MaterialTechnicalResourceNodeService mtrNodeService;
    final OilDensityMassConversionTableService oilDensityMassConversionTableService;
    final ResourceBundle messagesBundle;

    @Getter
    TransshipmentActDto transshipmentAct;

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
    @Setter
    String conversionTableNumber;
    @Getter
    @Setter
    BigDecimal density15;
    @Getter
    @Setter
    BigDecimal density20;
    @Getter
    @Setter
    UomDto density15Uom;
    @Getter
    @Setter
    UomDto density20Uom;
    @Getter
    @Setter
    BigDecimal massFractionWater;
    @Getter
    @Setter
    BigDecimal massFractionSediments;
    @Getter
    @Setter
    BigDecimal massFractionSulfur;
    @Getter
    @Setter
    BigDecimal massFractionChlorineSalts;
    @Getter
    @Setter
    BigDecimal massFractionChlorineSaltsMg;

    TransshipmentActPositionEditor positionEditor;

    @Lazy
    @Autowired
    public void setPositionEditor(TransshipmentActPositionEditor positionEditor) {
        this.positionEditor = positionEditor;
    }

    @Override
    public void prepare(TransshipmentActDto transshipmentAct) {
        this.transshipmentAct = transshipmentAct;
        fillVolumes();
        fillVolumeWeightRecalculationParams();
        sortPositions();
        positionEditor.close();
    }

    public void validate() {
        if (isEmptyPositions()) {
            Toasts.showError(messagesBundle.getString("needAtLeastOnePositionInTransshipmentAct"));
            Faces.validationFailed();
            return;
        }

        if (isSeaShipment()
                && !isSameNominationPositions()) {
            Toasts.showError(messagesBundle.getString("incompatibleNominationPositionsInBillOfLadingPosition"));
            Faces.validationFailed();
            return;
        }

        if (!allPositionsHaveVolume()) {
            Toasts.showError(messagesBundle.getString("needToFillVolumeForAllPositionsInTransshipmentAct"));
            Faces.validationFailed();
            return;
        }

        boolean isOutside = transshipmentAct.getActType().isOutside();
        if (!isOutside && transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT) {
            if (!isAllPositionsHaveUniqueShipments()) {
                Toasts.showError(messagesBundle.getString("allPositionsMustHaveUniqueShipments"));
                Faces.validationFailed();
                return;
            }

            if (!isAllPositionsHaveShipmentFieldCorrespondingWithPreviousAct()) {
                Faces.validationFailed();
                return;
            }
        }

        if (!isOutside && transshipmentAct.getCargoType() == CargoType.OIL) {
            if (!isAllPlanBatchesFromPositionsHaveSameBusinessOperation()) {
                Toasts.showError(messagesBundle.getString("thereAreDifferentBusinessOperationsInPlanBatches"));
                Faces.validationFailed();
                return;
            }

            if (!isAllPositionsHaveUniquePlanBatches()) {
                Toasts.showError(messagesBundle.getString("allPositionsMustHaveUniquePlanBatches"));
                Faces.validationFailed();
                return;
            }
        }
    }

    private boolean isEmptyPositions() {
        return transshipmentAct.getPositions()
                .stream()
                .allMatch(TransshipmentActPositionDto::isDeleted);
    }

    private boolean allPositionsHaveVolume() {
        return transshipmentAct.getPositions()
                .stream()
                .allMatch(t -> t.getAmount() != null);
    }

    /**
     * Метод проверяет соответствие поля {@code shipment} в {@link TransshipmentActPositionDto}
     * с позициями Первичного документа предыдущего плеча {@code previousTransshipmentAct}.
     *
     * @return true - если у позиций Первичного документа поле
     *         {@code previousTransshipmentAct} == null в {@link TransshipmentActPositionDto}
     *         или у всех позиций указанная отгрузка
     *         присутствует в позициях первичного документа предыдущего плеча<br>
     *         иначе false
     */
    private boolean isAllPositionsHaveShipmentFieldCorrespondingWithPreviousAct() {
        //TODO investigate approach to improve performance within getting positions data from previous act
        var previousTransshipmentActs = activePositionsStream()
                .map(TransshipmentActPositionDto::getPreviousTransshipmentAct)
                .filter(Objects::nonNull)
                .map(TransshipmentActDto::getId)
                .map(transshipmentActService::get)
                .collect(Collectors.toList());

        for (TransshipmentActPositionDto pos : getActivePositions()) {
            if (pos.getPreviousTransshipmentAct() == null) {
                continue;
            }

            boolean isPresentShipmentInPreviousAct = previousTransshipmentActs.stream()
                    .filter(prevAct -> prevAct.equals(pos.getPreviousTransshipmentAct()))
                    .flatMap(prevAct -> prevAct.getPositions().stream())
                    .map(TransshipmentActPositionDto::getShipment)
                    .collect(Collectors.toSet())
                    .contains(pos.getShipment());

            if (!isPresentShipmentInPreviousAct) {
                String errorMsg = MessageFormat.format(
                        messagesBundle.getString("shipmentInActsPositionDoesNotExistInPreviousTransshipmentAct"),
                        pos.getPreviousTransshipmentAct().getNumber());
                Toasts.showError(errorMsg);
                return false;
            }
        }

        return true;
    }

    private boolean isAllPlanBatchesFromPositionsHaveSameBusinessOperation() {
        return activePositionsStream()
                .map(TransshipmentActPositionDto::getPlanBatch)
                .filter(Objects::nonNull)
                .map(PlanBatchDto::getBusinessOperation)
                .collect(Collectors.toSet())
                .size() == 1;
    }

    private boolean isAllPositionsHaveUniquePlanBatches() {
        var activePositions = getActivePositions();

        var planBatches = ObjectUtils.extractElementFieldsToCollection(
                activePositions,
                TransshipmentActPositionDto::getPlanBatch,
                HashSet::new);

        if (CollectionUtils.isEmpty(planBatches)) {
            return true;
        }

        return planBatches.size() == activePositions.size();
    }

    private boolean isAllPositionsHaveUniqueShipments() {
        var activePositions = getActivePositions();

        var uniqueShipmentsWithContainerNumbers = activePositions.stream()
                .map(pos -> Pair.of(pos.getShipment(), extractField(pos.getContainerNumber(), Function.identity(), "")))
                .distinct()
                .count();

        return uniqueShipmentsWithContainerNumbers == activePositions.size();
    }

    private boolean isSameNominationPositions() {
        return activePositionsStream()
                .map(TransshipmentActPositionDto::getTankerloadPosition)
                .filter(Objects::nonNull)
                .map(ActPosition::new)
                .distinct()
                .count() < 2;
    }

    public boolean isMaterialFieldDisabled() {
        return activePositionsStream()
                .anyMatch(pos -> pos.getShipment() != null || pos.getPreviousTransshipmentAct() != null);
    }

    @Override
    public void save() {
        saveVolumes();
        saveVolumeWeightRecalculationParams();
        ensureMaterialTechnicalResource();

        RequestResult<TransshipmentActDto> result = transshipmentActService.save(transshipmentAct);

        if (!CollectionUtils.isEmpty(result.getMessages())) {
            printMessages(result.getMessages(), result.isFailure());
        }

        if (result.isFailure()) {
            val messages = Objects.requireNonNullElse(result.getMessages(), List.<String>of())
                    .stream()
                    .filter(StringUtils::hasText)
                    .collect(Collectors.joining(System.lineSeparator()));
            Messages.addGlobalError(messages);
        }
    }

    private void printMessages(List<String> messages, boolean isFailure) {
        if (messages.isEmpty()) {
            return;
        }

        if (!isFailure) {
            messages.forEach(m -> Toasts.showInfo(messagesBundle.getString(m)));
        } else {
            messages.forEach(m -> Toasts.showError(messagesBundle.getString(m)));
        }
    }

    public void countVolumesFromPositions() {
        if (!transshipmentAct.getPositions().isEmpty()) {
            volumeTon = activePositionsStream()
                    .map(this::getPositionVolume)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal::add)
                    .orElse(null);

            volumeTonGross = activePositionsStream()
                    .map(t -> findAmount(t.getAdditionalAmounts(), Uom.TON_GROSS, null))
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal::add)
                    .orElse(null);

            volumeTonAstm = activePositionsStream()
                    .map(t -> findAmount(t.getAdditionalAmounts(), Uom.TON_ASTM, null))
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal::add)
                    .orElse(null);

            onVolumeTonsChange();
        }
    }

    private void saveVolumes() {
        transshipmentAct.getAdditionalAmounts().clear();

        if (volumeTon != null) {
            UomDto uom = uomService.getByCode(Uom.TON);
            transshipmentAct.setAmount(AmountDto.builder()
                    .value(volumeTon)
                    .uom(uom)
                    .build());
        }

        if (volumeTonGross != null) {
            UomDto uom = uomService.getByCode(Uom.TON_GROSS);
            transshipmentAct.getAdditionalAmounts()
                    .add(AmountDto.builder()
                            .value(volumeTonGross)
                            .uom(uom)
                            .build());
        }

        if (volumeTonAstm != null) {
            UomDto uom = uomService.getByCode(Uom.TON_ASTM);
            transshipmentAct.getAdditionalAmounts()
                    .add(AmountDto.builder()
                            .value(volumeTonAstm)
                            .uom(uom)
                            .build());
        }

        if (volumeBarrels != null) {
            UomDto uom = uomService.getByCode(Uom.BARREL);
            transshipmentAct.getAdditionalAmounts()
                    .add(AmountDto.builder()
                            .value(volumeBarrels)
                            .uom(uom)
                            .build());
        }
    }

    private void saveVolumeWeightRecalculationParams() {
        List<VolumeWeightRecalculationParamDto> recalculationParams = new ArrayList<>();

        if (StringUtils.hasText(conversionTableNumber)) {
            saveRecalculationParam(conversionTableNumber,
                    VolumeWeightRecalculationParamDto::setStringValue,
                    OilQualityIndicator.CONVERSION_TABLE_NUMBER,
                    null,
                    recalculationParams);
        }

        if (density15 != null) {
            saveRecalculationParam(density15,
                    OilQualityIndicator.DENSITY_15,
                    density15Uom,
                    recalculationParams);
        }

        if (density20 != null) {
            saveRecalculationParam(density20,
                    OilQualityIndicator.DENSITY_20,
                    density20Uom,
                    recalculationParams);
        }

        if (massFractionWater != null) {
            saveRecalculationParam(massFractionWater,
                    OilQualityIndicator.MASS_FRACTION_WATER,
                    null,
                    recalculationParams);
        }

        if (massFractionSediments != null) {
            saveRecalculationParam(massFractionSediments,
                    OilQualityIndicator.MASS_FRACTION_SEDIMENTS,
                    null,
                    recalculationParams);
        }

        if (massFractionSulfur != null) {
            saveRecalculationParam(massFractionSulfur,
                    OilQualityIndicator.MASS_FRACTION_SULFUR,
                    null,
                    recalculationParams);
        }

        if (massFractionChlorineSalts != null) {
            saveRecalculationParam(massFractionChlorineSalts,
                    OilQualityIndicator.MASS_FRACTION_CHLORINE_SALTS,
                    null,
                    recalculationParams);
        }

        if (massFractionChlorineSaltsMg != null) {
            saveRecalculationParam(massFractionChlorineSaltsMg,
                    OilQualityIndicator.MASS_FRACTION_CHLORINE_SALTS_MG,
                    null,
                    recalculationParams);
        }

        transshipmentAct.setVolumeWeightRecalculationParams(recalculationParams);
    }

    private void saveRecalculationParam(BigDecimal value,
                                        OilQualityIndicator indicator,
                                        UomDto uom,
                                        List<VolumeWeightRecalculationParamDto> recalculationParams) {
        saveRecalculationParam(value, VolumeWeightRecalculationParamDto::setValue, indicator, uom, recalculationParams);
    }

    private <T> void saveRecalculationParam(T value,
                                            BiConsumer<VolumeWeightRecalculationParamDto, T> fieldSetter,
                                            OilQualityIndicator indicator,
                                            UomDto uom,
                                            List<VolumeWeightRecalculationParamDto> recalculationParams) {

        VolumeWeightRecalculationParamDto param = findRecalculationParam(indicator)
                .orElseGet(() -> VolumeWeightRecalculationParamDto.builder()
                        .id(UUID.randomUUID())
                        .qualityIndicator(indicator)
                        .build());

        fieldSetter.accept(param, value);
        param.setUom(uom);
        recalculationParams.add(param);
    }

    private void ensureMaterialTechnicalResource() {
        if (transshipmentAct.getCargoType() == CargoType.OIL) {
            transshipmentAct.setMaterial(mtrNodeService.getByCode(KsssCodeConstants.MaterialTechnicalResources.OIL));
        }
    }

    private void fillVolumes() {
        if (transshipmentAct.getAmount() != null && transshipmentAct.getAmount().getValue() != null) {
            volumeTon = transshipmentAct.getAmount().getValue();
        } else if (!transshipmentAct.getPositions().isEmpty()) {
            countVolumesFromPositions();
        } else {
            volumeTon = null;
        }

        volumeTonGross = findAmount(transshipmentAct.getAdditionalAmounts(), Uom.TON_GROSS, null);
        volumeTonAstm = findAmount(transshipmentAct.getAdditionalAmounts(), Uom.TON_ASTM, null);
        volumeBarrels = findAmount(transshipmentAct.getAdditionalAmounts(), Uom.BARREL, null);
    }

    private BigDecimal findAmount(Collection<AmountDto> amounts, String uomCode, BigDecimal defaultValue) {
        return findAmount(amounts, uomCode)
                .map(AmountDto::getValue)
                .orElse(defaultValue);
    }

    private Optional<AmountDto> findAmount(Collection<AmountDto> amounts, String uomCode) {
        return amounts.stream()
                .filter(amount -> Objects.equals(uomCode, amount.getUom().getCode()))
                .findAny();
    }

    public BigDecimal getPositionVolume(TransshipmentActPositionDto position) {
        if (position.getAmount() == null) {
            return null;
        }
        return position.getAmount()
                .getValue()
                .multiply(UomUtils.getConversionRate(position.getAmount().getUom().getCode(), Uom.TON));
    }

    private void fillVolumeWeightRecalculationParams() {
        conversionTableNumber = findRecalculationParamValue(OilQualityIndicator.CONVERSION_TABLE_NUMBER,
                VolumeWeightRecalculationParamDto::getStringValue);
        density15 = findRecalculationParamValue(OilQualityIndicator.DENSITY_15);
        density20 = findRecalculationParamValue(OilQualityIndicator.DENSITY_20);
        massFractionWater = findRecalculationParamValue(OilQualityIndicator.MASS_FRACTION_WATER);
        massFractionSediments = findRecalculationParamValue(OilQualityIndicator.MASS_FRACTION_SEDIMENTS);
        massFractionSulfur = findRecalculationParamValue(OilQualityIndicator.MASS_FRACTION_SULFUR);
        massFractionChlorineSalts = findRecalculationParamValue(OilQualityIndicator.MASS_FRACTION_CHLORINE_SALTS);
        massFractionChlorineSaltsMg = findRecalculationParamValue(OilQualityIndicator.MASS_FRACTION_CHLORINE_SALTS_MG);

        UomDto uom = uomService.getByCode(Uom.GRAM_PER_CUBIC_CENTIMETER);
        density15Uom = findRecalculationParamUom(OilQualityIndicator.DENSITY_15, uom);
        density20Uom = findRecalculationParamUom(OilQualityIndicator.DENSITY_20, uom);
    }

    private void sortPositions() {
        transshipmentAct.getPositions()
                .sort(getPositionsComparator());
    }

    private Comparator<TransshipmentActPositionDto> getPositionsComparator() {
        return Comparator.<TransshipmentActPositionDto, String>comparing(pos -> pos.getShipment() != null
                        ? pos.getShipment().getWaybillNumber()
                        : null, nullsLast(naturalOrder()))
                .thenComparing(pos -> pos.getPreviousTransshipmentAct() != null
                        ? pos.getPreviousTransshipmentAct().getNumber()
                        : null, nullsLast(naturalOrder()))
                .thenComparing(pos -> pos.getPlanBatch() != null
                        ? pos.getPlanBatch().getId()
                        : null, nullsLast(naturalOrder()));
    }

    private BigDecimal findRecalculationParamValue(OilQualityIndicator oilQualityIndicator) {
        return findRecalculationParamValue(oilQualityIndicator, VolumeWeightRecalculationParamDto::getValue);
    }

    private <T> T findRecalculationParamValue(OilQualityIndicator oilQualityIndicator,
                                              Function<VolumeWeightRecalculationParamDto, T> fieldExtractor) {
        return findRecalculationParam(oilQualityIndicator)
                .map(fieldExtractor)
                .orElse(null);
    }

    private UomDto findRecalculationParamUom(OilQualityIndicator oilQualityIndicator, UomDto defaultUom) {
        return findRecalculationParam(oilQualityIndicator)
                .map(VolumeWeightRecalculationParamDto::getUom)
                .orElse(defaultUom);
    }

    private Optional<VolumeWeightRecalculationParamDto> findRecalculationParam(
            OilQualityIndicator oilQualityIndicator) {

        return transshipmentAct.getVolumeWeightRecalculationParams()
                .stream()
                .filter(param -> Objects.equals(oilQualityIndicator, param.getQualityIndicator()))
                .findFirst();
    }

    public TransshipmentActPositionDto createPosition() {
        return TransshipmentActPositionDto.builder()
                .id(UUID.randomUUID())
                .transshipmentAct(transshipmentAct)
                .build();
    }

    public void removePosition(TransshipmentActPositionDto position) {
        position.setDeleted(true);
        countVolumesFromPositions();
    }

    public void addAdditionalDocument() {
        AdditionalDocumentDto additionalDocument = AdditionalDocumentDto.builder()
                .id(UUID.randomUUID())
                .build();

        transshipmentAct.getAdditionalDocuments()
                .add(additionalDocument);
    }

    public void removeAdditionalDocument(AdditionalDocumentDto additionalDocument) {
        transshipmentAct.getAdditionalDocuments().remove(additionalDocument);
    }

    public void onDensity20Change() {
        if (conversionTableNumber == null) {
            Toasts.showError(messagesBundle.getString("thereIsNoConversionTableNumber"));
            return;
        }

        var oilDensityMassConversionTablePosition = findOilDensityMassConversionTablePosition();

        if (oilDensityMassConversionTablePosition.isEmpty()) {
            Toasts.showError(messagesBundle.getString("enteredDensityAt20DegreeNotFound"));
            density15 = null;
            volumeBarrels = null;
            return;
        }

        updateDataWithinOilDensityMassConversionTable(oilDensityMassConversionTablePosition);
    }

    public void onVolumeTonsChange() {
        var oilDensityMassConversionTablePosition = findOilDensityMassConversionTablePosition();

        if (oilDensityMassConversionTablePosition.isEmpty() || volumeTon == null) {
            volumeBarrels = null;
            return;
        }

        updateDataWithinOilDensityMassConversionTable(oilDensityMassConversionTablePosition);
    }

    public void updateDataWithinOilDensityMassConversionTable(String quantityConversionTable) {
        conversionTableNumber = quantityConversionTable;

        var oilDensityMassConversionTablePosition = findOilDensityMassConversionTablePosition();

        updateDataWithinOilDensityMassConversionTable(oilDensityMassConversionTablePosition);
    }

    private void updateDataWithinOilDensityMassConversionTable(
            Optional<OilDensityMassConversionTablePositionDto> conversionTablePositionOpt) {
        if (conversionTablePositionOpt.isPresent()) {
            var conversionTablePosition = conversionTablePositionOpt.get();

            density15 = conversionTablePosition.getDensity15();

            if (volumeTon == null) {
                Toasts.showError(messagesBundle.getString("thereIsNoVolumeTonToCalculateVolumeBarrels"));
                return;
            }

            volumeBarrels = calculateBarrels(volumeTon, conversionTablePosition.getKbbl());

            transshipmentAct.getPositions()
                    .forEach(pos ->
                            updateDataWithinOilDensityMassConversionTableForPositions(pos, conversionTablePosition));
        }
    }

    private void updateDataWithinOilDensityMassConversionTableForPositions(
            TransshipmentActPositionDto actPosition,
            OilDensityMassConversionTablePositionDto conversionTablePosition) {
        AmountDto tonAmount = actPosition.getAmount();
        if (tonAmount != null && tonAmount.getValue() != null) {
            UomDto barrelUom = uomService.getByCode(Uom.BARREL);

            Optional<AmountDto> positionAmountOpt = findAmount(actPosition.getAdditionalAmounts(), Uom.BARREL);
            if (positionAmountOpt.isPresent()) {
                AmountDto positionBarrelAmount = positionAmountOpt.get();
                actPosition.getAdditionalAmounts().removeIf(aa -> aa.getUom().equals(positionBarrelAmount.getUom()));
            }

            actPosition.getAdditionalAmounts().add(AmountDto.builder()
                            .value(calculateBarrels(tonAmount.getValue(), conversionTablePosition.getKbbl()))
                            .uom(barrelUom)
                            .build());
        }
    }

    private BigDecimal calculateBarrels(BigDecimal tons, BigDecimal kbbl) {
        if (tons == null || kbbl == null) {
            return BigDecimal.ZERO;
        }

        return tons.multiply(kbbl).setScale(3, RoundingMode.DOWN);
    }

    private Optional<OilDensityMassConversionTablePositionDto> findOilDensityMassConversionTablePosition() {
        if (!StringUtils.hasText(conversionTableNumber) || density20 == null) {
            return Optional.empty();
        }

        return oilDensityMassConversionTableService.findPosition(conversionTableNumber, density20);
    }

    public boolean hasSeaShipmentConditionFilledFields() {
        return isSeaShipment()
                && transshipmentAct.getPositions()
                    .stream()
                    .anyMatch(p -> !p.isDeleted());
    }

    public boolean isSeaShipment() {
        return transshipmentAct != null
                && transshipmentAct.getActType().getActionType() == ActionType.DISPATCH
                && transshipmentAct.getShipmentCondition().isSea();
    }

    public ShipmentConditionDto getShipmentCondition() {
        if (transshipmentAct.getActType().getActionType() == ActionType.RECEIPT) {
            return transshipmentAct.getShipmentCondition();
        }
        return null;
    }

    private List<TransshipmentActPositionDto> getActivePositions() {
        return activePositionsStream().collect(Collectors.toList());
    }

    private Stream<TransshipmentActPositionDto> activePositionsStream() {
        return activePositionsStream(transshipmentAct);
    }

    private Stream<TransshipmentActPositionDto> activePositionsStream(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getPositions()
                .stream()
                .filter(pos -> !pos.isDeleted());
    }

    @EqualsAndHashCode
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    private static class ActPosition implements Serializable {
        LoadingInstructionDto loadingInstruction;
        TankerloadDto tankerload;
        Integer billOfLadingPlanNumber;

        private ActPosition(TankerloadPositionDto tankerloadPosition) {
            this.loadingInstruction = tankerloadPosition.getLoadingInstruction();
            this.tankerload = tankerloadPosition.getTankerload();
            this.billOfLadingPlanNumber = tankerloadPosition.getBillOfLadingPlanNumber();
        }
    }
}
