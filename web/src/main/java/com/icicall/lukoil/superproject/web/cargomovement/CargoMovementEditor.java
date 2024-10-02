package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.contracts.ContractService;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.application.oildensitymassconversiontables.OilDensityMassConversionTableService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom;
import com.icicall.lukoil.superproject.common.contracts.ContractDataDto;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.contracts.ContractPositionDto;
import com.icicall.lukoil.superproject.common.utils.UomUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.OilQualityIndicator;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.VolumeWeightRecalculationParamDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.oildensitymassconversiontables.OilDensityMassConversionTablePositionDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.web.cargomovement.toastresolver.TransshipmentActEditorValidatorToastResolver;
import com.icicall.lukoil.superproject.web.cargomovement.toastresolver.TransshipmentActValidatorToastResolver;
import com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidator;
import com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorHolder;
import com.icicall.lukoil.superproject.web.transshipmentacttypes.TransshipmentActTypes;
import com.icicall.lukoil.superproject.web.utils.CargoMovementUtils;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Faces;
import org.omnifaces.util.Messages;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorMessage.buildErrorMessage;
import static com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorMessage.buildInfoMessage;
import static com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorMessage.buildMessageByStatus;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoMovementEditor implements EditorController<TransshipmentActDto> {
    final TransshipmentActService transshipmentActService;
    final TransshipmentActValidator transshipmentActValidator;
    final UomService uomService;
    final MaterialTechnicalResourceNodeService mtrNodeService;
    final OilDensityMassConversionTableService oilDensityMassConversionTableService;
    final TransshipmentActTypes transshipmentActTypes;
    final TankerloadService tankerloadService;
    final ResourceBundle messagesBundle;
    final ResourceBundle transshipmentActsBundle;
    final ContractService contractService;
    final User currentUser;
    final UserService userService;

    @Getter
    TransshipmentActDto transshipmentAct;

    /**
     * Поле хранит статус на момент открытия редактора.
     */
    ApprovalStatus previousStatus;

    /**
     * Поле показывает указан ли текущий документ в поле "Номер предыдущего плеча".
     */
    @Getter
    boolean hasLinkedDocuments;

    @Getter
    @Setter
    PlanBatchDto planBatch;
    @Getter
    @Setter
    String customsCargoDeclaration;
    @Getter
    @Setter
    TankerloadPositionDto tankerloadPosition;

    @Getter
    @Setter
    BigDecimal volumeTon;
    @Getter
    @Setter
    UomDto volumeTonUom;
    @Getter
    List<UomDto> availableUoms = new ArrayList<>();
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
    @Getter
    List<AdditionalDocumentType> availableAdditionalDocumentTypes;
    @Getter
    List<TankerloadPositionDto> generalTankerloadPositions = new ArrayList<>();
    @Getter
    Map<String, BigDecimal> customCargoDeclarationVolumes = new HashMap<>();
    @Getter
    @Setter
    ContractDataDto salesContract;
    User userWithEnclosedInformation;

    TransshipmentActPositionEditor positionEditor;
    TransshipmentActValidatorToastResolver toastResolver;

    @Lazy
    @Autowired
    public void setPositionEditor(TransshipmentActPositionEditor positionEditor) {
        this.positionEditor = positionEditor;
    }

    @Override
    public void prepare(TransshipmentActDto transshipmentAct) {
        this.transshipmentAct = transshipmentAct;
        this.previousStatus = transshipmentAct.getApprovalStatus();
        this.toastResolver = new TransshipmentActEditorValidatorToastResolver(messagesBundle);
        this.hasLinkedDocuments = transshipmentActService.hasLinkedDocuments(transshipmentAct.getId());
        userWithEnclosedInformation = userService.build(currentUser.getId(), true);
        fillVolumes();
        fillVolumeWeightRecalculationParams();
        calculateVolumeInCustomCargoDeclarations();
        sortPositions();
        fillAvailableUoms();
        if (transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT && isSeaShipment()) {
            fillSalesContract();
            fillGeneralTankerloadPositions();
        }
        updateGeneralFields();
        fillAvailableAdditionalDocumentTypes();
        positionEditor.close();
    }

    /**
     * Метод предоставляет возможность заполнить коллекцию
     * {@link CargoMovementEditor#getCustomCargoDeclarationVolumes() customCargoDeclarationVolumes},
     * которая отражает суммарное кол-во объемов позиций акта разбитым по ВГТД.
     * <br>
     * Метод вызывается при открытии редактора, сохранении позиции и пометке позиции на удаление.
     * <br>
     * Просчет идет в рамках временных таможенных деклараций
     * (ввиду реализации поля с ГТД, как inputText, подразумевается, что будут вводить данные ВГТД).
     */
    private void calculateVolumeInCustomCargoDeclarations() {
        if (transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT) {
            customCargoDeclarationVolumes = activePositionsStream()
                    .filter(pos -> StringUtils.hasText(pos.getCustomsCargoDeclaration()))
                    .collect(Collectors.groupingBy(
                            TransshipmentActPositionDto::getCustomsCargoDeclaration,
                            Collectors.reducing(BigDecimal.ZERO, pos -> pos.getAmount().getValue(), BigDecimal::add)));
        }
    }

    public void validate() {
        if (positionEditor.isOpened()) {
            toastResolver.show(buildErrorMessage("savePositionBeforeParent"));
            Faces.validationFailed();
        }

        var validatorValuesHolder = new TransshipmentActValidatorHolder(transshipmentAct, volumeTon, volumeTonUom);
        var message = transshipmentActValidator.validateTransshipmentAct(validatorValuesHolder);

        if (!message.isEmpty()) {
            toastResolver.show(message);

            if (message.isError()) {
                Faces.validationFailed();
            }
        }
    }

    private void fillAvailableUoms() {
        if (!availableUoms.isEmpty()) {
            return;
        }

        if (transshipmentAct.getCargoType() == CargoType.OIL) {
            availableUoms = List.of(uomService.getByCode(Uom.TON), uomService.getByCode(Uom.TON_ASTM));
        }
    }

    private void fillSalesContract() {
        if (transshipmentAct.getSalesContractPosition() == null) {
            salesContract = null;
            return;
        }

        ContractDataDto.ContractDataDtoBuilder contractDataDtoBuilder = ContractDataDto.builder()
                .fullNumber(transshipmentAct.getSalesContract().getFullNumber())
                .additionalAgreementNumber(transshipmentAct.getSalesContract().getAdditionalAgreementNumber());

        if (transshipmentAct.getSalesContractSupplyCondition() != null
                && transshipmentAct.getSalesContractSupplyDirection() != null) {
            contractDataDtoBuilder.supplyConditionId(transshipmentAct.getSalesContractSupplyCondition().getId())
                    .supplyConditionName(transshipmentAct.getSalesContractSupplyCondition().getName())
                    .supplyDirectionId(transshipmentAct.getSalesContractSupplyDirection().getId())
                    .supplyDirectionName(transshipmentAct.getSalesContractSupplyDirection().getName());
        }

        salesContract = contractDataDtoBuilder.build();
    }

    private void fillGeneralTankerloadPositions() {
        generalTankerloadPositions.clear();

        if (!isTankerloadsFieldsNotRequired()) {
            TankerloadPositionsSearchCriteria searchCriteria = TankerloadPositionsSearchCriteria.builder()
                    .tanker(transshipmentAct.getTanker())
                    .transshipmentPoint(transshipmentAct.getTransshipmentPoint())
                    .material(transshipmentAct.getMaterial())
                    .date(transshipmentAct.getDate())
                    .cargoType(transshipmentAct.getCargoType())
                    .draft(false)
                    .build();

            generalTankerloadPositions.addAll(tankerloadService.getAllTankerloadPositions(searchCriteria));
        }

        if (generalTankerloadPositions.isEmpty()) {
            tankerloadPosition = null;
        }
    }

    private void updateGeneralFields() {
        planBatch = null;
        customsCargoDeclaration = null;
        tankerloadPosition = null;

        if (transshipmentAct.getCargoType() != CargoType.OIL
                && isSinglePositionField(TransshipmentActPositionDto::getPlanBatch)) {

            planBatch = getGeneralField(TransshipmentActPositionDto::getPlanBatch);
        }

        if (isSinglePositionField(TransshipmentActPositionDto::getCustomsCargoDeclaration)) {
            customsCargoDeclaration = getGeneralField(TransshipmentActPositionDto::getCustomsCargoDeclaration);
        }

        if (transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT
                && isSeaShipment()
                && !isTankerloadsFieldsNotRequired()
                && isSinglePositionField(TransshipmentActPositionDto::getTankerloadPosition)) {

            tankerloadPosition = getGeneralField(TransshipmentActPositionDto::getTankerloadPosition);
        }
    }

    private <T> boolean isSinglePositionField(Function<TransshipmentActPositionDto, T> mapper) {
        return activePositionsStream()
                .map(mapper)
                .distinct()
                .count() == 1;
    }

    private <T> T getGeneralField(Function<TransshipmentActPositionDto, T> mapper) {
        return activePositionsStream()
                .map(mapper)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

    private void updateVolumeTonUom() {
        if (transshipmentAct.getAmount() != null && transshipmentAct.getAmount().getUom() != null) {
            volumeTonUom = transshipmentAct.getAmount().getUom();
            return;
        }
        volumeTonUom = uomService.getUomBy(transshipmentAct.getShipmentCondition(), transshipmentAct.getCargoType());
    }

    public void changePositionsVolumeTonWithUom() {
        if (!transshipmentAct.getPositions().isEmpty()) {
            for (TransshipmentActPositionDto position : transshipmentAct.getPositions()) {
                if (position.getAmount() != null && !position.isDeleted()) {

                    updatePositionVolumeUom(position);
                }
            }
            volumeTonGost = activePositionsStream()
                    .map(t -> findAmount(t.getAdditionalAmounts(), Uom.TON, null))
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal::add)
                    .orElse(null);
        }
    }

    private void updatePositionVolumeUom(TransshipmentActPositionDto position) {
        position.setAmount(
                AmountDto.builder()
                        .uom(volumeTonUom)
                        .value(position.getAmount().getValue())
                        .build());

        if (Uom.TON.equals(volumeTonUom.getCode())) {
            BigDecimal newAmount = position.getAmount().getValue();
            updatePositionAdditionalTonAmount(position, newAmount);
        }
    }

    private void updatePositionAdditionalTonAmount(TransshipmentActPositionDto position,
                                                   BigDecimal newAmount) {
        List<AmountDto> existingAmounts = position.getAdditionalAmounts();

        findAmount(existingAmounts, Uom.TON).ifPresent(gostAmount ->
                addNewGostAmountToAdditionalAmounts(existingAmounts, gostAmount, newAmount));
    }

    private void addNewGostAmountToAdditionalAmounts(List<AmountDto> existingAmounts,
                                                     AmountDto oldGostAmount,
                                                     BigDecimal newAmount) {
        existingAmounts.remove(oldGostAmount);
        AmountDto newGostAmount = AmountDto.builder()
                .value(newAmount)
                .uom(oldGostAmount.getUom())
                .build();

        existingAmounts.add(newGostAmount);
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

        RequestResult<TransshipmentActDto> result = transshipmentActService.save(transshipmentAct,
                userWithEnclosedInformation.getEnclosedInformation().getCompanyId());

        result.getMessages()
                .stream()
                .filter(StringUtils::hasText)
                .map(message -> buildMessageByStatus(message, result.isFailure()))
                .forEach(toastResolver::show);

        if (result.isFailure()) {
            val messages = Objects.requireNonNullElse(result.getMessages(), List.<String>of())
                    .stream()
                    .filter(StringUtils::hasText)
                    .collect(Collectors.joining(System.lineSeparator()));
            Messages.addGlobalError(messages);
        }
    }

    private void countVolumesFromPositions() {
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

            volumeTonGost = activePositionsStream()
                    .map(t -> findAmount(t.getAdditionalAmounts(), Uom.TON, null))
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal::add)
                    .orElse(null);
        }
    }

    private void saveVolumes() {
        transshipmentAct.getAdditionalAmounts().clear();

        if (volumeTon != null) {
            if (transshipmentAct.getCargoType() != CargoType.OIL) {
                volumeTonUom = uomService.getByCode(Uom.TON);
            }
            transshipmentAct.setAmount(AmountDto.builder()
                    .value(volumeTon)
                    .uom(volumeTonUom)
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

        if (volumeTonGost != null) {
            UomDto uom = uomService.getByCode(Uom.TON);
            transshipmentAct.getAdditionalAmounts()
                    .add(AmountDto.builder()
                            .value(volumeTonGost)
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

        VolumeWeightRecalculationParamDto param = findRecalculationParam(
                transshipmentAct.getVolumeWeightRecalculationParams(), indicator)
                .orElseGet(() -> VolumeWeightRecalculationParamDto.builder()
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
        updateVolumeTonUom();
        volumeTonGross = findAmount(transshipmentAct.getAdditionalAmounts(), Uom.TON_GROSS, null);
        volumeTonGost = findAmount(transshipmentAct.getAdditionalAmounts(), Uom.TON, null);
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

    public BigDecimal getPreviousShoulderDeviation(TransshipmentActPositionDto position) {
        if (position.isDeleted()) {
            return null;
        }

        var previousAct = position.getPreviousTransshipmentAct();
        var shipment = position.getShipment();
        var inventoryPosition = position.getInventoryPositionSurplus();

        BigDecimal positionVolume = getPositionVolume(position);
        BigDecimal previousVolume;
        if (previousAct != null) {
            previousVolume = previousAct.getPositions()
                    .stream()
                    .filter(p -> !p.isDeleted()
                            && Objects.equals(p.getShipment(), shipment)
                            && Objects.equals(p.getInventoryPositionSurplus(), inventoryPosition))
                    .map(TransshipmentActPositionDto::getAmount)
                    .map(AmountDto::getValue)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        } else if (shipment != null) {
            previousVolume = shipment.getWeight();
        } else if (inventoryPosition != null) {
            previousVolume = inventoryPosition.getAmount().getValue();
        } else {
            previousVolume = positionVolume;
        }

        return previousVolume.subtract(positionVolume);
    }

    private void fillVolumeWeightRecalculationParams() {
        fillVolumeWeightRecalculationParams(transshipmentAct.getVolumeWeightRecalculationParams(), true);
    }

    private void fillVolumeWeightRecalculationParams(List<VolumeWeightRecalculationParamDto> recalculationParams,
                                                     boolean updateConversionTableNumber) {
        if (updateConversionTableNumber) {
            conversionTableNumber = findRecalculationParamValue(recalculationParams,
                    OilQualityIndicator.CONVERSION_TABLE_NUMBER,
                    VolumeWeightRecalculationParamDto::getStringValue);
        }

        density15 = findRecalculationParamValue(recalculationParams,
                OilQualityIndicator.DENSITY_15);
        density20 = findRecalculationParamValue(recalculationParams,
                OilQualityIndicator.DENSITY_20);
        massFractionWater = findRecalculationParamValue(recalculationParams,
                OilQualityIndicator.MASS_FRACTION_WATER);
        massFractionSediments = findRecalculationParamValue(recalculationParams,
                OilQualityIndicator.MASS_FRACTION_SEDIMENTS);
        massFractionSulfur = findRecalculationParamValue(recalculationParams,
                OilQualityIndicator.MASS_FRACTION_SULFUR);
        massFractionChlorineSalts = findRecalculationParamValue(recalculationParams,
                OilQualityIndicator.MASS_FRACTION_CHLORINE_SALTS);
        massFractionChlorineSaltsMg = findRecalculationParamValue(recalculationParams,
                OilQualityIndicator.MASS_FRACTION_CHLORINE_SALTS_MG);

        UomDto uom = uomService.getByCode(Uom.GRAM_PER_CUBIC_CENTIMETER);
        density15Uom = findRecalculationParamUom(recalculationParams, OilQualityIndicator.DENSITY_15, uom);
        density20Uom = findRecalculationParamUom(recalculationParams, OilQualityIndicator.DENSITY_20, uom);
    }

    private BigDecimal findRecalculationParamValue(List<VolumeWeightRecalculationParamDto> recalculationParams,
                                                   OilQualityIndicator oilQualityIndicator) {
        return findRecalculationParamValue(
                recalculationParams,
                oilQualityIndicator,
                VolumeWeightRecalculationParamDto::getValue);
    }

    private <T> T findRecalculationParamValue(List<VolumeWeightRecalculationParamDto> recalculationParams,
                                              OilQualityIndicator oilQualityIndicator,
                                              Function<VolumeWeightRecalculationParamDto, T> fieldExtractor) {
        return findRecalculationParam(recalculationParams, oilQualityIndicator)
                .map(fieldExtractor)
                .orElse(null);
    }

    private UomDto findRecalculationParamUom(List<VolumeWeightRecalculationParamDto> recalculationParams,
                                             OilQualityIndicator oilQualityIndicator,
                                             UomDto defaultUom) {
        return findRecalculationParam(recalculationParams, oilQualityIndicator)
                .map(VolumeWeightRecalculationParamDto::getUom)
                .orElse(defaultUom);
    }

    private Optional<VolumeWeightRecalculationParamDto> findRecalculationParam(
            List<VolumeWeightRecalculationParamDto> recalculationParams,
            OilQualityIndicator oilQualityIndicator) {

        return recalculationParams.stream()
                .filter(param -> Objects.equals(oilQualityIndicator, param.getQualityIndicator()))
                .findFirst();
    }

    public TransshipmentActPositionDto createPosition() {
        var actBuilder = TransshipmentActPositionDto.builder()
                .id(UUID.randomUUID())
                .transshipmentAct(transshipmentAct);

        if (transshipmentAct.getCargoType() == CargoType.OIL) {
            actBuilder.primaryPosition(activePositionsStream().findAny().isEmpty());
        }

        return actBuilder.build();
    }

    public void removePosition(TransshipmentActPositionDto position) {
        position.setDeleted(true);
        updateActFields();
    }

    public void createAdditionalDocument() {
        AdditionalDocumentDto additionalDocument = AdditionalDocumentDto.builder()
                .build();

        addAdditionalDocument(additionalDocument);
    }

    public void removeAdditionalDocument(AdditionalDocumentDto additionalDocument) {
        transshipmentAct.getAdditionalDocuments().remove(additionalDocument);
    }

    public void copyAdditionalDocument(AdditionalDocumentDto additionalDocument) {
        AdditionalDocumentDto newAdditionalDocument = AdditionalDocumentDto.builder()
                .date(additionalDocument.getDate())
                .number(additionalDocument.getNumber())
                .type(additionalDocument.getType())
                .stampDate(additionalDocument.getStampDate())
                .build();

        addAdditionalDocument(newAdditionalDocument);
    }

    private void addAdditionalDocument(AdditionalDocumentDto additionalDocument) {
        transshipmentAct.getAdditionalDocuments().add(additionalDocument);
    }

    public void onDensity20Change() {
        if (density20 == null) {
            clearVolumeBarrels();
            return;
        }

        if (conversionTableNumber == null) {
            toastResolver.show(buildErrorMessage("thereIsNoConversionTableNumber"));
            return;
        }

        var oilDensityMassConversionTablePosition = findOilDensityMassConversionTablePosition();

        if (oilDensityMassConversionTablePosition.isEmpty()) {
            toastResolver.show(buildErrorMessage("densityAt20DegreeNotFound"));
            density15 = null;
            clearVolumeBarrels();
            return;
        }

        if (!transshipmentAct.hasPrimaryPosition()) {
            ToastAssistant.showInfo(
                    messagesBundle.getString("thereIsNoSelectedPrimaryPositionToMakeCorrectCalculation"));
        }

        updateDataWithinOilDensityMassConversionTable(oilDensityMassConversionTablePosition);
    }

    /**
     * Вызывается при открытии редактора и обновлении позиции.
     */
    private void updateBarrelsByOilDensityMassConversionTable() {
        if (density20 != null) {
            var oilDensityMassConversionTablePosition = findOilDensityMassConversionTablePosition();

            if (oilDensityMassConversionTablePosition.isEmpty() || volumeTon == null) {
                clearVolumeBarrels();
                return;
            }

            updateDataWithinOilDensityMassConversionTable(oilDensityMassConversionTablePosition);
        }
    }

    /**
     * Вызывается при выборе Плановой партии в позиции документа.
     *
     * @param quantityConversionTable Номер таблицы конвертации из сбытового контракта плановой партии.
     */
    public void updateDataWithinOilDensityMassConversionTable(String quantityConversionTable) {
        if (transshipmentAct.isNewlyCreated()
                && transshipmentAct.getActType().getActionType() == ActionType.COMMISSION_ACCEPTANCE
                && transshipmentAct.getCargoType() == CargoType.OIL) {

            return;
        }

        conversionTableNumber = quantityConversionTable;

        var oilDensityMassConversionTablePosition = findOilDensityMassConversionTablePosition();

        updateDataWithinOilDensityMassConversionTable(oilDensityMassConversionTablePosition);
    }

    /**
     * Метод запускает логику расчета объемов баррелей для основного документа и его позиций.
     * Вызывается в случаях:
     * При изменении поля плотности при 20;
     * При открытии редактора и обновлении позиции;
     * При выборе Плановой партии в позиции документа
     */
    private void updateDataWithinOilDensityMassConversionTable(
            Optional<OilDensityMassConversionTablePositionDto> conversionTablePositionOpt) {
        if (conversionTablePositionOpt.isEmpty() || density20 == null) {
            return;
        }

        var conversionTablePosition = conversionTablePositionOpt.get();

        density15 = conversionTablePosition.getDensity15();

        if (volumeTon == null) {
            toastResolver.show(buildErrorMessage("thereIsNoMassTonToCalculateVolumeBarrels"));
            clearVolumeBarrels();
            return;
        }

        BigDecimal kbbl = conversionTablePosition.getKbbl();

        volumeBarrels = kbbl == null
                ? BigDecimal.ZERO
                : volumeTon.multiply(kbbl).setScale(3, RoundingMode.DOWN);

        clearPositionBarrelAmount();

        activePositionsStream()
                .filter(pos -> !pos.isPrimaryPosition())
                .forEach(this::calculateNonPrimaryPositionBarrelAmount);

        activePositionsStream()
                .filter(TransshipmentActPositionDto::isPrimaryPosition)
                .findAny()
                .ifPresent(this::calculatePrimaryPositionBarrelAmount);
    }

    private void calculateNonPrimaryPositionBarrelAmount(TransshipmentActPositionDto position) {
        AmountDto tonAmount = position.getAmount();

        if (tonAmount == null || tonAmount.getValue() == null) {
            return;
        }

        var barrelVolume = tonAmount.getValue()
                .multiply(volumeBarrels)
                .divide(volumeTon, 3, RoundingMode.DOWN);

        position.getAdditionalAmounts().add(AmountDto.builder()
                .value(barrelVolume)
                .uom(uomService.getByCode(Uom.BARREL))
                .build());
    }

    private void calculatePrimaryPositionBarrelAmount(TransshipmentActPositionDto primaryPosition) {
        AmountDto tonAmount = primaryPosition.getAmount();

        if (tonAmount == null || tonAmount.getValue() == null) {
            return;
        }

        var act = primaryPosition.getTransshipmentAct();
        var barrelsSumNonPrimaryPositions = act.getPositions()
                .stream()
                .filter(pos -> !pos.isPrimaryPosition() && !pos.isDeleted())
                .map(pos -> findAmount(pos.getAdditionalAmounts(), Uom.BARREL, BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        var primaryPositionBarrelAmount = volumeBarrels.subtract(barrelsSumNonPrimaryPositions)
                .setScale(3, RoundingMode.HALF_UP);

        primaryPosition.getAdditionalAmounts().add(AmountDto.builder()
                .value(primaryPositionBarrelAmount)
                .uom(uomService.getByCode(Uom.BARREL))
                .build());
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

    public List<TransshipmentActTypeDto> getPreviousActAvailableTypes() {
        return transshipmentActTypes.getAvailableActTypes(transshipmentAct.getActType().getActionType(),
                transshipmentAct.getShipmentCondition());
    }

    public ShipmentConditionDto getPreviousActShipmentCondition() {
        if (transshipmentAct.getActType().getActionType() == ActionType.RECEIPT) {
            return transshipmentAct.getShipmentCondition();
        }
        return null;
    }

    private Stream<TransshipmentActPositionDto> activePositionsStream() {
        return activePositionsStream(transshipmentAct);
    }

    private Stream<TransshipmentActPositionDto> activePositionsStream(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getPositions()
                .stream()
                .filter(pos -> !pos.isDeleted());
    }

    public boolean isPlanBatchDisabled() {
        return isApproved()
                || transshipmentAct.getActType().isOutside()
                || isNoActivePositionsPresent();
    }

    public boolean isCustomCargoDeclarationDisabled() {
        return isApproved()
                || isNoActivePositionsPresent();
    }

    public boolean isTankerloadPositionDisabled() {
        return isApproved()
                || isNoActivePositionsPresent();
    }

    public boolean isTankerDisabled() {
        return (hasSeaShipmentConditionFilledFields() && !isTankerloadsFieldsNotRequired()) || isApproved();
    }

    private boolean isNoActivePositionsPresent() {
        return activePositionsStream()
                .findAny()
                .isEmpty();
    }

    public void onAdditionalDocumentTypeChange(AdditionalDocumentDto additionalDocument) {
        if (additionalDocument.getType() == AdditionalDocumentType.CARGO_MANIFEST_STAMP_DATE) {
            additionalDocument.setNumber(transshipmentActsBundle.getString("withoutNumber"));
            additionalDocument.setDate(additionalDocument.getStampDate());
        }
    }

    public void onStampDateChange(AdditionalDocumentDto additionalDocument) {
        if (additionalDocument.getType() == AdditionalDocumentType.CARGO_MANIFEST_STAMP_DATE) {
            additionalDocument.setDate(additionalDocument.getStampDate());
        }
    }

    private void fillAvailableAdditionalDocumentTypes() {
        if (isSeaShipment()) {
            availableAdditionalDocumentTypes = Arrays.asList(AdditionalDocumentType.values());
        } else {
            availableAdditionalDocumentTypes = Arrays.stream(AdditionalDocumentType.values())
                    .filter(type -> type != AdditionalDocumentType.CARGO_MANIFEST_STAMP_DATE)
                    .collect(Collectors.toList());
        }
    }

    public boolean isApproved() {
        return previousStatus == ApprovalStatus.APPROVED;
    }

    public boolean isTankerloadsFieldsNotRequired() {
        return transshipmentAct != null
                && isSeaShipment()
                && transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT
                && CargoMovementUtils.isNotFobOrCfrSupplyCondition(transshipmentAct.getSalesContractSupplyCondition());
    }

    /**
     * Метод позволяет обновить данные во вкладке "Качественные характеристики".
     * @param additionalDocument Дополнительный документ с типом "Сертификат качества" на основе которого будет
     *                           производиться поиск Первичного документа с идентичными данными полей
     *                           {@code number} и {@code date} у {@link AdditionalDocumentDto}
     */
    public void updateQualityParamsByTransshipmentAct(AdditionalDocumentDto additionalDocument) {
        if (transshipmentAct.getApprovalStatus() == ApprovalStatus.APPROVED
                || transshipmentAct.getCargoType() != CargoType.OIL) {
            return;
        }

        if (additionalDocument.getType() != AdditionalDocumentType.QUALITY_CERTIFICATE
                || !StringUtils.hasText(additionalDocument.getNumber())
                || additionalDocument.getDate() == null) {
            return;
        }

        var volumeWeightRecalculationParams = transshipmentActService.findVolumeWeightRecalcParamsByAdditionalDocument(
                transshipmentAct.getId(), additionalDocument);

        if (CollectionUtils.isEmpty(volumeWeightRecalculationParams)) {
            toastResolver.show(buildInfoMessage("unableToFindCorrespondingTransshipmentAct"));
            return;
        }

        fillVolumeWeightRecalculationParams(volumeWeightRecalculationParams, false);

        onDensity20Change();

        toastResolver.show(buildInfoMessage("dataInQualitativeCharacteristicsTabHaveBeenChanged"));
    }

    /**
     * Метод позволяет проверить, есть ли у {@code transshipmentAct} тип "Сертификат качества"
     * в коллекции Дополнительных документов.
     *
     * @return true, если хотя бы у одного элемента коллекции Дополнительных документов
     *         поле {@code type} равно {@link AdditionalDocumentType#QUALITY_CERTIFICATE}, иначе false.
     */
    public boolean isPresentQualityCertificate() {
        return transshipmentAct != null
                && transshipmentAct.getAdditionalDocuments()
                    .stream()
                    .map(AdditionalDocumentDto::getType)
                    .anyMatch(t -> t == AdditionalDocumentType.QUALITY_CERTIFICATE);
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

    public YearMonth getShippingPeriod() {
        if (transshipmentAct.getDate() == null) {
            return null;
        }
        return YearMonth.from(transshipmentAct.getDate());
    }

    public void onGeneralPlanBatchChange() {
        updatePositions(p -> p.setPlanBatch(planBatch));
    }

    public void onGeneralCustomsCargoDeclarationChange() {
        updatePositions(p -> p.setCustomsCargoDeclaration(customsCargoDeclaration));
        calculateVolumeInCustomCargoDeclarations();
    }

    public void onSalesContractChange() {
        if (salesContract == null) {
            transshipmentAct.setSalesContract(null);
            transshipmentAct.setSalesContractPosition(null);
            transshipmentAct.setSalesContractSupplyCondition(null);

            return;
        }

        ContractDto contract = contractService.get(salesContract.getContractId());

        ContractPositionDto position = contractService.getPosition(salesContract.getContractPositionId());

        position.getIncotermsItems().stream()
                .filter(Objects::nonNull)
                .filter(inc -> inc.getSupplyDirection().getId().equals(salesContract.getSupplyDirectionId())
                        && inc.getSupplyCondition().getId().equals(salesContract.getSupplyConditionId()))
                .forEach(inc -> {
                    transshipmentAct.setSalesContractSupplyCondition(inc.getSupplyCondition());
                    transshipmentAct.setSalesContractSupplyDirection(inc.getSupplyDirection());
                });

        transshipmentAct.setSalesContract(contract);
        transshipmentAct.setSalesContractPosition(position);

        if (isTankerloadsFieldsNotRequired()) {
            fillGeneralTankerloadPositions();
            positionEditor.getAvailableTankerloadPositions().clear();
            updatePositions(p -> p.setTankerloadPosition(null));
        }
    }

    public void onGeneralTankerloadPositionChange() {
        updatePositions(p -> p.setTankerloadPosition(tankerloadPosition));
        transshipmentAct.setTanker(tankerloadPosition.getTankerload().getTanker());
    }

    private void updatePositions(Consumer<TransshipmentActPositionDto> setter) {
        activePositionsStream()
                .forEach(setter);

        if (isActivePositionEditorOpened()) {
            positionEditor.resetPositionField(setter);
        }
    }

    public void onValidationFieldChange() {
        if (transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT && isSeaShipment()
                && !isTankerloadsFieldsNotRequired()) {
            fillGeneralTankerloadPositions();
        }
        positionEditor.updateValidationFields(transshipmentAct);
    }

    public void onDocumentDateChange() {
        onValidationFieldChange();
        transshipmentAct.setDeliveryDate(transshipmentAct.getDate());
    }

    public void onMaterialChange() {
        if (isSeaShipment() && !isTankerloadsFieldsNotRequired()) {
            activePositionsStream()
                    .forEach(p -> p.setTankerloadPosition(getSuitablePosition(p)));

            if (isActivePositionEditorOpened()) {
                positionEditor.updateTankerloadPositions();
            }

            if (transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT) {
                fillGeneralTankerloadPositions();
                updateGeneralFields();
            }
        }
    }

    private boolean isActivePositionEditorOpened() {
        return positionEditor != null
                && positionEditor.isOpened()
                && !positionEditor.getPosition().isDeleted();
    }

    public void updateActFields() {
        updateGeneralFields();
        updateTankerAndTransshipmentPoint();
        countVolumesFromPositions();
        updateBarrelsByOilDensityMassConversionTable();
        calculateVolumeInCustomCargoDeclarations();
    }

    private void updateTankerAndTransshipmentPoint() {
        List<TankerloadPositionDto> tankerloadPositions = activePositionsStream()
                .map(TransshipmentActPositionDto::getTankerloadPosition)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (isSeaShipment() && !CollectionUtils.isEmpty(tankerloadPositions)) {
            if (transshipmentAct.getTransshipmentPoint() == null) {
                transshipmentAct.setTransshipmentPoint(
                        tankerloadPositions.stream()
                                .map(TankerloadPositionDto::getTankerload)
                                .map(TankerloadDto::getDeparturePoint)
                                .findFirst()
                                .orElse(null));
            }

            if (transshipmentAct.getTanker() == null) {
                transshipmentAct.setTanker(
                        tankerloadPositions.stream()
                                .map(TankerloadPositionDto::getTankerload)
                                .map(TankerloadDto::getTanker)
                                .filter(Objects::nonNull)
                                .findFirst()
                                .orElse(null));
            }

            if (transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT
                    && !isTankerloadsFieldsNotRequired()) {
                fillGeneralTankerloadPositions();
            }
        }
    }

    private TankerloadPositionDto getSuitablePosition(TransshipmentActPositionDto transshipmentActPosition) {
        Integer planBatchId = extractField(transshipmentActPosition.getPlanBatch(), PlanBatchDto::getId);
        UUID currentTankerloadPositionId = extractField(transshipmentActPosition.getTankerloadPosition(),
                TankerloadPositionDto::getId);

        TankerloadPositionsSearchCriteria searchCriteria =
                buildTankerloadPositionSearchCriteria(planBatchId, currentTankerloadPositionId);

        return tankerloadService.getSuitableTankerloadPosition(searchCriteria)
                .orElse(null);
    }

    private TankerloadPositionsSearchCriteria buildTankerloadPositionSearchCriteria(Integer planBatchId,
                                                                                    UUID currentTankerloadPositionId) {
        return TankerloadPositionsSearchCriteria.builder()
                .tanker(transshipmentAct.getTanker())
                .transshipmentPoint(transshipmentAct.getTransshipmentPoint())
                .planBatchId(planBatchId)
                .material(transshipmentAct.getMaterial())
                .date(transshipmentAct.getDate())
                .cargoType(transshipmentAct.getCargoType())
                .currentTankerloadPositionId(currentTankerloadPositionId)
                .readinessStatus(ReadinessStatus.COMPLETE)
                .draft(false)
                .build();
    }

    private void clearVolumeBarrels() {
        volumeBarrels = null;

        clearPositionBarrelAmount();
    }

    private void clearPositionBarrelAmount() {
        activePositionsStream()
                .forEach(pos -> pos.getAdditionalAmounts()
                        .removeIf(additionalAmount -> additionalAmount.getUom().getCode().equals(Uom.BARREL)));
    }
}
