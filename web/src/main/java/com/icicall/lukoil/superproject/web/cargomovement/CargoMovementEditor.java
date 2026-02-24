package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.contracts.ContractService;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.application.oildensitymassconversiontables.OilDensityMassConversionTableService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActDataProvider;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom;
import com.icicall.lukoil.superproject.common.contracts.ContractDataDto;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.contracts.ContractPositionDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.utils.UomUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.LinkedCustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.QualityIndicator;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.VolumeWeightRecalculationParamDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.BarrelRoundingMode;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.oildensitymassconversiontables.OilDensityMassConversionTableDto;
import com.icicall.lukoil.superproject.common.web.oildensitymassconversiontables.OilDensityMassConversionTablePositionDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils;
import com.icicall.lukoil.superproject.web.cargomovement.toastresolver.TransshipmentActEditorValidatorToastResolver;
import com.icicall.lukoil.superproject.web.cargomovement.toastresolver.TransshipmentActValidatorToastResolver;
import com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidator;
import com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorHolder;
import com.icicall.lukoil.superproject.web.transshipmentacttypes.TransshipmentActTypes;
import com.icicall.lukoil.superproject.web.uoms.Uoms;
import com.icicall.lukoil.superproject.web.utils.EditableData;
import com.icicall.lukoil.superproject.web.utils.OilDensityMassConversionTables;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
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
import java.util.Collections;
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

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.SupplyConditionKsss.CFR;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.SupplyConditionKsss.FOB;
import static com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus.APPROVED;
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
public class CargoMovementEditor
        implements EditorController<EditableData<TransshipmentActDto, TransshipmentActPositionDto>> {

    final TransshipmentActService transshipmentActService;
    final TransshipmentActDataProvider actDataProvider;
    final TransshipmentActValidator transshipmentActValidator;
    final Uoms uoms;
    final MaterialTechnicalResourceNodeService mtrNodeService;
    final OilDensityMassConversionTableService oilDensityMassConversionTableService;
    final TransshipmentActTypes transshipmentActTypes;
    final TankerloadService tankerloadService;
    final ResourceBundle messagesBundle;
    final ContractService contractService;
    final User currentUser;
    final UserService userService;
    final OilDensityMassConversionTables oilDensityMassConversionTables;

    @Getter
    TransshipmentActDto transshipmentAct;

    /**
     * Поле хранит статус на момент открытия редактора.
     */
    ApprovalStatus previousStatus;

    /**
     * Поле показывает, был ли передан текущий документ в S/4 на момент открытия редактора.
     */
    boolean hasEverBeenIntegrated;

    /**
     * Поле показывает есть ли у текущего документа дочерние.
     */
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
    @Setter
    BigDecimal actualHumidity;
    @Getter
    @Setter
    BigDecimal reducedHumidity;
    @Getter
    @Setter
    BarrelRoundingMode barrelRoundingMode;
    @Getter
    List<AdditionalDocumentType> availableAdditionalDocumentTypes;
    @Getter
    List<TankerloadPositionDto> generalTankerloadPositions = new ArrayList<>();
    @Getter
    Map<String, BigDecimal> customCargoDeclarationVolumes = new HashMap<>();
    @Getter
    @Setter
    ContractDataDto salesContract;
    @Getter
    List<LinkedCustomCargoDeclarationDto> linkedCustomCargoDeclarations = new ArrayList<>();
    @Getter
    @Setter
    Boolean routeChangeIndicator;
    @Getter
    @Setter
    Integer activeTabIndex;
    User userWithEnclosedInformation;

    TransshipmentActPositionEditor positionEditor;
    TransshipmentActValidatorToastResolver toastResolver;

    @Lazy
    @Autowired
    public void setPositionEditor(TransshipmentActPositionEditor positionEditor) {
        this.positionEditor = positionEditor;
    }

    @Override
    public void prepare(EditableData<TransshipmentActDto, TransshipmentActPositionDto> actData) {
        this.transshipmentAct = actData.getEntity();
        this.previousStatus = transshipmentAct.getApprovalStatus();
        this.toastResolver = new TransshipmentActEditorValidatorToastResolver(messagesBundle);
        this.hasLinkedDocuments = transshipmentActService.hasLinkedDocuments(transshipmentAct.getId());
        userWithEnclosedInformation = userService.build(currentUser.getId(), true);
        hasEverBeenIntegrated = transshipmentActService.hasEverBeenIntegrated(transshipmentAct.getId());

        fillVolumes();
        fillVolumeWeightRecalculationParams();
        calculateVolumeInCustomCargoDeclarations();
        sortPositions();
        fillAvailableUoms();
        fillSalesContract();
        fillAvailableGeneralTankerloadPositions();
        updateGeneralFields();
        fillAvailableAdditionalDocumentTypes();
        fillLinkedCustomCargoDeclarations();
        positionEditor.close();

        actData.attemptPositionSelection(transshipmentAct.getPositions(),
                position -> {
                    positionEditor.prepare(position);
                    positionEditor.open();
                },
                () -> ToastAssistant.showError(messagesBundle.getString("positionRecordNotFound")));

        if (activeTabIndex != null) {
            activeTabIndex = 0;
        }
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

    public List<String> getConfirmationMessages() {
        if (isNecessaryToFillPlanBatches())  {
            return List.of(messagesBundle.getString("positionsWithEmptyPlanBatchExist"));
        }

        return Collections.emptyList();
    }

    public void validate() {
        if (positionEditor.isOpened()) {
            toastResolver.show(buildErrorMessage("savePositionBeforeParent"));
            Faces.validationFailed();
        }

        var validatorValuesHolder = new TransshipmentActValidatorHolder(transshipmentAct,
                volumeTon, volumeTonUom, volumeTonGross, conversionTableNumber,
                density15, density20, massFractionWater, massFractionSediments, massFractionSulfur,
                massFractionChlorineSalts, massFractionChlorineSaltsMg, actualHumidity, reducedHumidity);

        var messages = transshipmentActValidator.validateTransshipmentAct(validatorValuesHolder);

        if (CollectionUtils.isEmpty(messages)) {
            return;
        }

        for (var message : messages) {
            if (!message.isEmpty()) {
                toastResolver.show(message);

                if (message.isError()) {
                    Faces.validationFailed();
                    break;
                }
            }
        }
    }

    private void fillAvailableUoms() {
        if (!availableUoms.isEmpty()) {
            return;
        }

        if (transshipmentAct.getCargoType() == CargoType.OIL) {
            availableUoms = List.of(uoms.getByCode(Uom.TON), uoms.getByCode(Uom.TON_ASTM));
        }
    }

    private void fillSalesContract() {
        if (transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT
                && isSeaShipment()
                && transshipmentAct.getSalesContractPosition() != null) {

            ContractDataDto.ContractDataDtoBuilder contractDataDtoBuilder = ContractDataDto.builder()
                    .fullNumber(transshipmentAct.getSalesContract().getFullNumber())
                    .additionalAgreementNumber(transshipmentAct.getSalesContract().getAdditionalAgreementNumber());

            if (transshipmentAct.getSalesContractSupplyCondition() != null
                    && transshipmentAct.getSalesContractSupplyDirection() != null) {

                contractDataDtoBuilder.supplyConditionId(transshipmentAct.getSalesContractSupplyCondition().getId())
                        .supplyConditionName(transshipmentAct.getSalesContractSupplyCondition().getName())
                        .supplyDirection(transshipmentAct.getSalesContractSupplyDirection());
            }

            salesContract = contractDataDtoBuilder.build();
        } else {
            salesContract = null;
        }
    }

    private void fillAvailableGeneralTankerloadPositions() {
        generalTankerloadPositions.clear();

        if (isOilProductWithEnabledTankerloadSearch()) {
            generalTankerloadPositions.addAll(tankerloadService.getAllTankerloadPositions(
                    buildTankerloadPositionSearchCriteria(null, null)));
        }

        if (generalTankerloadPositions.isEmpty()) {
            tankerloadPosition = null;
        }
    }

    private void fillLinkedCustomCargoDeclarations() {
        linkedCustomCargoDeclarations.clear();
        linkedCustomCargoDeclarations.addAll(
                transshipmentActService.getLinkedCustomCargoDeclarations(transshipmentAct.getId()));
    }

    private void updateGeneralFields() {
        planBatch = null;
        customsCargoDeclaration = null;
        tankerloadPosition = null;
        routeChangeIndicator = null;

        if (transshipmentAct.getCargoType() != CargoType.OIL
                && isSinglePositionField(TransshipmentActPositionDto::getPlanBatch)) {

            planBatch = getGeneralField(TransshipmentActPositionDto::getPlanBatch);
        }

        if (isSinglePositionField(TransshipmentActPositionDto::getCustomsCargoDeclaration)) {
            customsCargoDeclaration = getGeneralField(TransshipmentActPositionDto::getCustomsCargoDeclaration);
        }

        if (isOilProductWithEnabledTankerloadSearch()
                && isSinglePositionField(TransshipmentActPositionDto::getTankerloadPosition)) {

            tankerloadPosition = getGeneralField(TransshipmentActPositionDto::getTankerloadPosition);
        }

        if (isSinglePositionField(TransshipmentActPositionDto::getRouteChangeIndicator)) {
            routeChangeIndicator = getGeneralField(TransshipmentActPositionDto::getRouteChangeIndicator);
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
        volumeTonUom = uoms.getUomBy(transshipmentAct.getShipmentCondition(), transshipmentAct.getCargoType());
    }

    public void onMeasurementSystemChange() {
        if (CollectionUtils.isEmpty(transshipmentAct.getPositions())) {
            return;
        }

        activePositionsStream().forEach(this::updatePositionAmounts);

        volumeTonGost = sumActivePositionAdditionalAmountsByUom(Uom.TON);
    }

    private void updatePositionAmounts(TransshipmentActPositionDto position) {
        if (position.getAmount() == null) {
            return;
        }

        BigDecimal volume = position.getAmount().getValue();

        AmountDto newAmount = buildAmount(volume, volumeTonUom);
        position.setAmount(newAmount);

        if (Uom.TON.equals(volumeTonUom.getCode())) {
            List<AmountDto> existingAmounts = position.getAdditionalAmounts();

            findAmount(existingAmounts, Uom.TON)
                    .ifPresent(existingAmounts::remove);

            existingAmounts.add(newAmount);
        }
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
            volumeTon = sumActivePositionAmounts();
            volumeTonGost = sumActivePositionAdditionalAmountsByUom(Uom.TON);

            if (!(transshipmentAct.getActType().isBillOfLading()
                    && transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT)) {
                volumeTonGross = sumActivePositionAdditionalAmountsByUom(Uom.TON_GROSS);
            }
        }
    }

    public void recalculatePositionsTonGross() {
        if (transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT
                && transshipmentAct.getActType().isBillOfLading()) {

            activePositionsStream()
                    .forEach(position -> {
                        position.getAdditionalAmounts()
                                .removeIf(amount -> Objects.equals(amount.getUom().getCode(), Uom.TON_GROSS));

                        Optional.ofNullable(volumeTonGross)
                                .map(grossVolume -> calculatePositionGrossAmount(position))
                                .ifPresent(grossVolume -> {
                                    UomDto uom = uoms.getByCode(KsssCodeConstants.Uom.TON_GROSS);
                                    val newAmount = AmountDto.builder()
                                            .uom(uom)
                                            .value(grossVolume)
                                            .build();
                                    position.getAdditionalAmounts().add(newAmount);
                                });
                    });
        }
    }

    private BigDecimal calculatePositionGrossAmount(@NonNull TransshipmentActPositionDto position) {
        return position.isPrimaryPosition()
                ? calculatePrimaryPositionGrossAmount()
                : calculateNonPrimaryPositionGrossAmount(position);
    }

    private BigDecimal calculatePrimaryPositionGrossAmount() {
        val nonPrimaryPositionsGrossAmount = activePositionsStream()
                .filter(position -> !position.isPrimaryPosition())
                .map(this::calculateNonPrimaryPositionGrossAmount)
                .reduce(BigDecimal::add)
                .orElse(BigDecimal.ZERO);

        return volumeTonGross.subtract(nonPrimaryPositionsGrossAmount);
    }

    private BigDecimal calculateNonPrimaryPositionGrossAmount(@NonNull TransshipmentActPositionDto position) {
        val positionTonValue = extractField(position.getAmount(), AmountDto::getValue);

        if (positionTonValue == null || BigDecimalUtils.isNullOrZero(volumeTon)) {
            return BigDecimal.ZERO;
        }

        return positionTonValue
                .multiply(volumeTonGross)
                .divide(volumeTon, 100, RoundingMode.HALF_UP)
                .setScale(3, RoundingMode.DOWN);
    }

    private void saveVolumes() {
        transshipmentAct.getAdditionalAmounts().clear();

        if (volumeTon != null) {
            if (transshipmentAct.getCargoType() != CargoType.OIL) {
                volumeTonUom = uoms.getByCode(Uom.TON);
            }
            transshipmentAct.setAmount(buildAmount(volumeTon, volumeTonUom));
        }

        if (volumeTonGross != null) {
            UomDto uom = uoms.getByCode(Uom.TON_GROSS);
            transshipmentAct.getAdditionalAmounts().add(buildAmount(volumeTonGross, uom));
        }

        if (volumeTonGost != null) {
            UomDto uom = uoms.getByCode(Uom.TON);
            transshipmentAct.getAdditionalAmounts().add(buildAmount(volumeTonGost, uom));
        }

        if (volumeBarrels != null) {
            UomDto uom = uoms.getByCode(Uom.BARREL);
            transshipmentAct.getAdditionalAmounts().add(buildAmount(volumeBarrels, uom));
        }
    }

    private void saveVolumeWeightRecalculationParams() {
        List<VolumeWeightRecalculationParamDto> recalculationParams = new ArrayList<>();

        if (StringUtils.hasText(conversionTableNumber)) {
            saveRecalculationParam(conversionTableNumber,
                    VolumeWeightRecalculationParamDto::setStringValue,
                    QualityIndicator.CONVERSION_TABLE_NUMBER,
                    null,
                    recalculationParams);
        }

        if (density15 != null) {
            saveRecalculationParam(density15,
                    QualityIndicator.DENSITY_15,
                    density15Uom,
                    recalculationParams);
        }

        if (density20 != null) {
            saveRecalculationParam(density20,
                    QualityIndicator.DENSITY_20,
                    density20Uom,
                    recalculationParams);
        }

        if (massFractionWater != null) {
            saveRecalculationParam(massFractionWater,
                    QualityIndicator.MASS_FRACTION_WATER,
                    null,
                    recalculationParams);
        }

        if (massFractionSediments != null) {
            saveRecalculationParam(massFractionSediments,
                    QualityIndicator.MASS_FRACTION_SEDIMENTS,
                    null,
                    recalculationParams);
        }

        if (massFractionSulfur != null) {
            saveRecalculationParam(massFractionSulfur,
                    QualityIndicator.MASS_FRACTION_SULFUR,
                    null,
                    recalculationParams);
        }

        if (massFractionChlorineSalts != null) {
            saveRecalculationParam(massFractionChlorineSalts,
                    QualityIndicator.MASS_FRACTION_CHLORINE_SALTS,
                    null,
                    recalculationParams);
        }

        if (massFractionChlorineSaltsMg != null) {
            saveRecalculationParam(massFractionChlorineSaltsMg,
                    QualityIndicator.MASS_FRACTION_CHLORINE_SALTS_MG,
                    null,
                    recalculationParams);
        }

        if (transshipmentAct.getCargoType() == CargoType.OIL) {
            saveRecalculationParam(extractField(barrelRoundingMode, BarrelRoundingMode::name),
                    VolumeWeightRecalculationParamDto::setStringValue,
                    QualityIndicator.BARREL_ROUNDING_MODE,
                    null,
                    recalculationParams);
        }

        if (actualHumidity != null) {
            saveRecalculationParam(actualHumidity,
                    QualityIndicator.ACTUAL_HUMIDITY,
                    null,
                    recalculationParams);
        }

        if (reducedHumidity != null) {
            saveRecalculationParam(reducedHumidity,
                    QualityIndicator.REDUCED_HUMIDITY,
                    null,
                    recalculationParams);
        }

        transshipmentAct.setVolumeWeightRecalculationParams(recalculationParams);
    }

    private void saveRecalculationParam(BigDecimal value,
                                        QualityIndicator indicator,
                                        UomDto uom,
                                        List<VolumeWeightRecalculationParamDto> recalculationParams) {
        saveRecalculationParam(value, VolumeWeightRecalculationParamDto::setValue, indicator, uom, recalculationParams);
    }

    private <T> void saveRecalculationParam(T value,
                                            BiConsumer<VolumeWeightRecalculationParamDto, T> fieldSetter,
                                            QualityIndicator indicator,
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

    public BigDecimal getPositionGrossVolume(TransshipmentActPositionDto position) {
        return findAmount(position.getAdditionalAmounts(), Uom.TON_GROSS, null);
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

        if (previousVolume == null) {
            return null;
        }

        return positionVolume == null
                ? previousVolume
                : previousVolume.subtract(positionVolume);

    }

    private void fillVolumeWeightRecalculationParams() {
        fillVolumeWeightRecalculationOilParams(transshipmentAct.getVolumeWeightRecalculationParams(), true);
        fillVolumeWeightRecalculationHumidityParams(transshipmentAct.getVolumeWeightRecalculationParams());
    }

    private void fillVolumeWeightRecalculationOilParams(List<VolumeWeightRecalculationParamDto> recalculationParams,
                                                        boolean updateConversionTableNumber) {
        if (updateConversionTableNumber) {
            conversionTableNumber = findRecalculationParamValue(recalculationParams,
                    QualityIndicator.CONVERSION_TABLE_NUMBER,
                    VolumeWeightRecalculationParamDto::getStringValue);

            fillBarrelRoundingModeParams(recalculationParams);
        }

        density15 = findRecalculationParamValue(recalculationParams,
                QualityIndicator.DENSITY_15);
        density20 = findRecalculationParamValue(recalculationParams,
                QualityIndicator.DENSITY_20);
        massFractionWater = findRecalculationParamValue(recalculationParams,
                QualityIndicator.MASS_FRACTION_WATER);
        massFractionSediments = findRecalculationParamValue(recalculationParams,
                QualityIndicator.MASS_FRACTION_SEDIMENTS);
        massFractionSulfur = findRecalculationParamValue(recalculationParams,
                QualityIndicator.MASS_FRACTION_SULFUR);
        massFractionChlorineSalts = findRecalculationParamValue(recalculationParams,
                QualityIndicator.MASS_FRACTION_CHLORINE_SALTS);
        massFractionChlorineSaltsMg = findRecalculationParamValue(recalculationParams,
                QualityIndicator.MASS_FRACTION_CHLORINE_SALTS_MG);

        UomDto uom = uoms.getByCode(Uom.GRAM_PER_CUBIC_CENTIMETER);
        density15Uom = findRecalculationParamUom(recalculationParams, QualityIndicator.DENSITY_15, uom);
        density20Uom = findRecalculationParamUom(recalculationParams, QualityIndicator.DENSITY_20, uom);
    }

    private void fillBarrelRoundingModeParams(List<VolumeWeightRecalculationParamDto> recalculationParams) {
        VolumeWeightRecalculationParamDto recalculationParamValue = findRecalculationParamValue(recalculationParams,
                QualityIndicator.BARREL_ROUNDING_MODE,
                Function.identity());

        if (recalculationParamValue == null) {
            barrelRoundingMode = BarrelRoundingMode.DOWN;
            return;
        }

        barrelRoundingMode = Optional.ofNullable(recalculationParamValue.getStringValue())
                .map(BarrelRoundingMode::valueOf)
                .orElse(null);
    }

    private Optional<BarrelRoundingMode> findBarrelRoundingModeByOilDensityConversionTable() {
        return Optional.ofNullable(conversionTableNumber)
                .flatMap(oilDensityMassConversionTables::findByCode)
                .map(OilDensityMassConversionTableDto::getRoundingMode);
    }

    private void fillVolumeWeightRecalculationHumidityParams(
            List<VolumeWeightRecalculationParamDto> recalculationParams) {

        actualHumidity = findRecalculationParamValue(recalculationParams, QualityIndicator.ACTUAL_HUMIDITY);
        reducedHumidity = findRecalculationParamValue(recalculationParams, QualityIndicator.REDUCED_HUMIDITY);
    }

    private BigDecimal findRecalculationParamValue(List<VolumeWeightRecalculationParamDto> recalculationParams,
                                                   QualityIndicator qualityIndicator) {
        return findRecalculationParamValue(
                recalculationParams,
                qualityIndicator,
                VolumeWeightRecalculationParamDto::getValue);
    }

    private <T> T findRecalculationParamValue(List<VolumeWeightRecalculationParamDto> recalculationParams,
                                              QualityIndicator qualityIndicator,
                                              Function<VolumeWeightRecalculationParamDto, T> fieldExtractor) {
        return findRecalculationParam(recalculationParams, qualityIndicator)
                .map(fieldExtractor)
                .orElse(null);
    }

    private UomDto findRecalculationParamUom(List<VolumeWeightRecalculationParamDto> recalculationParams,
                                             QualityIndicator qualityIndicator,
                                             UomDto defaultUom) {
        return findRecalculationParam(recalculationParams, qualityIndicator)
                .map(VolumeWeightRecalculationParamDto::getUom)
                .orElse(defaultUom);
    }

    private Optional<VolumeWeightRecalculationParamDto> findRecalculationParam(
            List<VolumeWeightRecalculationParamDto> recalculationParams,
            QualityIndicator qualityIndicator) {

        return recalculationParams.stream()
                .filter(param -> Objects.equals(qualityIndicator, param.getQualityIndicator()))
                .findFirst();
    }

    public TransshipmentActPositionDto createPosition() {
        return TransshipmentActPositionDto.builder()
                .id(UUID.randomUUID())
                .transshipmentAct(transshipmentAct)
                .primaryPosition(transshipmentAct.getCargoType() == CargoType.OIL
                        && activePositionsStream().findAny().isEmpty())
                .copyOrNew(true)
                .build();
    }

    public void removePosition(TransshipmentActPositionDto position) {
        if (position.isCopyOrNew()) {
            transshipmentAct.getPositions().remove(position);
        } else {
            position.setDeleted(true);
        }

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

    public void onConversionTableNumberChange() {
        if (!StringUtils.hasText(conversionTableNumber)) {
            toastResolver.show(buildErrorMessage("thereIsNoConversionTableNumber"));
            barrelRoundingMode = BarrelRoundingMode.DOWN;
            clearVolumeBarrels();
            return;
        }

        if (!transshipmentAct.hasPrimaryPosition()) {
            ToastAssistant.showInfo(
                    messagesBundle.getString("thereIsNoSelectedPrimaryPositionToMakeCorrectCalculation"));
        }

        barrelRoundingMode = findBarrelRoundingModeByOilDensityConversionTable()
                .orElse(BarrelRoundingMode.DOWN);

        updateBarrelsByOilDensityMassConversionTable();
    }

    public void onBarrelRoundingModeChange() {
        if (barrelRoundingMode == null) {
            clearVolumeBarrels();
            return;
        }

        if (!StringUtils.hasText(conversionTableNumber)) {
            toastResolver.show(buildErrorMessage("thereIsNoConversionTableNumber"));
            clearVolumeBarrels();
            return;
        }

        if (!transshipmentAct.hasPrimaryPosition()) {
            ToastAssistant.showInfo(
                    messagesBundle.getString("thereIsNoSelectedPrimaryPositionToMakeCorrectCalculation"));
        }

        updateBarrelsByOilDensityMassConversionTable();
    }

    public void onDensity20Change() {
        if (density20 == null) {
            clearVolumeBarrels();
            return;
        }

        if (!StringUtils.hasText(conversionTableNumber)) {
            toastResolver.show(buildErrorMessage("thereIsNoConversionTableNumber"));
            clearVolumeBarrels();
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
     * Метод инициирует логику расчета объемов баррелей для основного документа и его позиций.<br>
     * Вызывается в случаях:<br>
     * При изменении поля Номер таблицы конвертации;<br>
     * При изменении поля Метод округления;<br>
     * При обновлении данных позиций (удаление или сохранение позиции);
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

        barrelRoundingMode = findBarrelRoundingModeByOilDensityConversionTable()
                .orElse(BarrelRoundingMode.DOWN);

        updateDataWithinOilDensityMassConversionTable(oilDensityMassConversionTablePosition);
    }

    /**
     * Метод запускает логику расчета объемов баррелей для основного документа и его позиций.<br>
     * Вызывается в случаях:
     * <br>
     * При изменении поля Номер таблицы конвертации;<br>
     * При изменении поля Метод округления;<br>
     * При обновлении данных позиций (удаление или сохранение позиции);<br>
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

        if (barrelRoundingMode == null) {
            toastResolver.show(buildErrorMessage("barrelRoundingModeNotSelected"));
            clearVolumeBarrels();
            return;
        }

        BigDecimal kbbl = conversionTablePosition.getKbbl();

        volumeBarrels = kbbl == null
                ? BigDecimal.ZERO
                : volumeTon.multiply(kbbl).setScale(3, barrelRoundingMode.getRoundingMode());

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
                .divide(volumeTon, 3, barrelRoundingMode.getRoundingMode());

        position.getAdditionalAmounts().add(buildAmount(barrelVolume, uoms.getByCode(Uom.BARREL)));
    }

    private void calculatePrimaryPositionBarrelAmount(TransshipmentActPositionDto primaryPosition) {
        AmountDto tonAmount = primaryPosition.getAmount();

        if (tonAmount == null || tonAmount.getValue() == null) {
            return;
        }

        var act = primaryPosition.getTransshipmentAct();
        var barrelsSumNonPrimaryPositions = activePositionsStream(act)
                .filter(pos -> !pos.isPrimaryPosition())
                .map(pos -> findAmount(pos.getAdditionalAmounts(), Uom.BARREL, BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        var primaryPositionBarrelAmount = volumeBarrels.subtract(barrelsSumNonPrimaryPositions);

        primaryPosition.getAdditionalAmounts()
                .add(buildAmount(primaryPositionBarrelAmount, uoms.getByCode(Uom.BARREL)));
    }

    private Optional<OilDensityMassConversionTablePositionDto> findOilDensityMassConversionTablePosition() {
        if (!StringUtils.hasText(conversionTableNumber) || density20 == null) {
            return Optional.empty();
        }

        return oilDensityMassConversionTableService.findPosition(conversionTableNumber, density20);
    }

    public boolean isSeaShipment() {
        return transshipmentAct != null
                && transshipmentAct.getActType().isDispatch()
                && transshipmentAct.getShipmentCondition().isSea();
    }

    public List<TransshipmentActTypeDto> getPreviousActAvailableTypes() {
        return transshipmentActTypes.getAvailableActTypes(transshipmentAct.getActType().getActionType(),
                transshipmentAct.getShipmentCondition());
    }

    public ShipmentConditionDto getPreviousActShipmentCondition() {
        if (transshipmentAct.getActType().isReceipt()) {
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

    public boolean isRouteChangeIndicatorDisabled() {
        return transshipmentAct == null
                || isApproved()
                || isNoActivePositionsPresent();
    }

    private boolean isNoActivePositionsPresent() {
        return activePositionsStream()
                .findAny()
                .isEmpty();
    }

    public void onAdditionalDocumentTypeChange(AdditionalDocumentDto additionalDocument) {
        if (additionalDocument.getType() == AdditionalDocumentType.CARGO_MANIFEST_STAMP_DATE) {
            additionalDocument.setNumber(actDataProvider.getDefaultNumber());
            additionalDocument.setDate(additionalDocument.getStampDate());
        }

        if (additionalDocument.getType() == AdditionalDocumentType.CERTIFICATE_OF_ORIGIN) {
            long certificateOfOriginCount = transshipmentAct.getAdditionalDocuments()
                    .stream()
                    .map(AdditionalDocumentDto::getType)
                    .filter(t -> t == AdditionalDocumentType.CERTIFICATE_OF_ORIGIN)
                    .count();

            if (certificateOfOriginCount > 1)  {
                additionalDocument.setType(null);
                toastResolver.show(buildErrorMessage("originalsCertificateAlreadyExists"));
                Faces.validationFailed();
                return;
            }
            setCertificateOfOriginDataToAdditionalDoc(additionalDocument);
        }
    }

    private void setCertificateOfOriginDataToAdditionalDoc(AdditionalDocumentDto additionalDocument) {
        additionalDocument.setOriginalsNumber(actDataProvider.resolveOriginalsNumber(transshipmentAct));
        additionalDocument.setDate(transshipmentAct.getDate());
        additionalDocument.setNumber(actDataProvider.getDefaultNumber());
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
                    .filter(type -> type != AdditionalDocumentType.CARGO_MANIFEST_STAMP_DATE
                            && type != AdditionalDocumentType.CERTIFICATE_OF_ORIGIN)
                    .collect(Collectors.toList());
        }
    }

    public boolean isApproved() {
        return previousStatus == APPROVED;
    }

    /**
     * Определяет, необходимо ли включать логику поиска подходящих позиций номинации. <br/>
     * Используется только для коносамента по Нефтепродуктам.
     *
     * <p>Поиск требуется, если условие поставки выбранной позиции контракта либо не задано,
     * либо имеет код FOB или CFR. Если условие поставки задано и не совпадает с FOB или CFR,
     * логика поиска должна быть отключена.
     *
     * @return {@code true}, если поиск позиций номинации необходим, иначе {@code false}.
     */
    public boolean isOilProductWithEnabledTankerloadSearch() {
        SupplyConditionDto supplyCondition = transshipmentAct.getSalesContractSupplyCondition();

        return transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT
                && isSeaShipment()
                && (supplyCondition == null
                    || List.of(FOB, CFR).contains(supplyCondition.getCode()));
    }

    /**
     * Метод позволяет обновить данные во вкладке "Качественные характеристики".
     * @param additionalDocument Дополнительный документ с типом "Сертификат качества" на основе которого будет
     *                           производиться поиск Первичного документа с идентичными данными полей
     *                           {@code number} и {@code date} у {@link AdditionalDocumentDto}
     */
    public void updateQualityParamsByTransshipmentAct(AdditionalDocumentDto additionalDocument) {
        if (transshipmentAct.getApprovalStatus() == APPROVED || transshipmentAct.getCargoType() != CargoType.OIL) {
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

        fillVolumeWeightRecalculationOilParams(volumeWeightRecalculationParams, false);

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
        } else {
            ContractDto contract = contractService.get(salesContract.getContractId());
            ContractPositionDto position = contractService.getPosition(salesContract.getContractPositionId());

            position.getIncotermsItems()
                    .stream()
                    .filter(Objects::nonNull)
                    .filter(inc ->
                            Objects.equals(inc.getSupplyDirection(), salesContract.getSupplyDirection())
                                    && inc.getSupplyCondition().getId().equals(salesContract.getSupplyConditionId()))
                    .forEach(inc -> {
                        transshipmentAct.setSalesContractSupplyCondition(inc.getSupplyCondition());
                        transshipmentAct.setSalesContractSupplyDirection(inc.getSupplyDirection());
                    });

            transshipmentAct.setSalesContract(contract);
            transshipmentAct.setSalesContractPosition(position);
        }

        updateTankerloadPositionFields(true);
    }

    public void onGeneralTankerloadPositionChange() {
        updatePositions(p -> p.setTankerloadPosition(tankerloadPosition));
        transshipmentAct.setTanker(tankerloadPosition.getTankerload().getTanker());
        transshipmentAct.setTransshipmentPoint(tankerloadPosition.getTankerload().getDeparturePoint());

        // Обновляем список позиций заново, так как после обновления поля позиция номинации,
        // обновился танкер, поэтому в списке доступных нужно отображать
        // позиции номинации с соответствующим танкером
        fillAvailableGeneralTankerloadPositions();
        if (isActivePositionEditorOpened()) {
            positionEditor.updateTankerloadPositionWithoutSubstitution();
        }
    }

    private void updatePositions(Consumer<TransshipmentActPositionDto> setter) {
        activePositionsStream()
                .forEach(setter);

        if (isActivePositionEditorOpened()) {
            positionEditor.resetPositionField(setter);
        }
    }

    public void onDocumentDateChange() {
        if (isSeaShipment()) {
            fillAvailableGeneralTankerloadPositions();
            if (isActivePositionEditorOpened()) {
                positionEditor.updateTankerloadPositionWithoutSubstitution();
            }
        }

        transshipmentAct.setDeliveryDate(transshipmentAct.getDate());
    }

    public void onOperationPointChange() {
        updateTankerloadPositionFields();
        updateDestinationPoint();
    }

    public void onTankerChange() {
        updateTankerloadPositionFields();
    }

    public void onMaterialChange() {
        updateTankerloadPositionFields();
    }

    private void updateTankerloadPositionFields() {
        updateTankerloadPositionFields(false);
    }

    /**
     * Данный метод отвечает за заполнение поля позиции номинации для всех неудаленных позиций.
     * А также обновляет список доступных значений и само поле ТН в редакторе позиции, если он открыт.
     * На последнем шаге происходит обновление доступных значений для общего поля позиция ТН в редакторе акта,
     * а также проставление значения самому общему полю, в случае если оно совпадает во всех позициях.
     */
    private void updateTankerloadPositionFields(boolean needToClean) {
        boolean searchEnabled = transshipmentAct.getCargoType() == CargoType.OIL && isSeaShipment()
                || isOilProductWithEnabledTankerloadSearch();

        if (searchEnabled || needToClean) {
            activePositionsStream()
                    .forEach(p -> p.setTankerloadPosition(searchEnabled
                            ? getSuitablePosition(p)
                            : null));

            if (isActivePositionEditorOpened()) {
                positionEditor.updateTankerloadPosition();
            }

            fillAvailableGeneralTankerloadPositions();
            updateGeneralFields();

            // В случае если выбрана общая позиция номинации,
            // и она одна во всем списке доступных, подставляем танкер и узел операции из нее
            if (tankerloadPosition != null && generalTankerloadPositions.size() == 1) {
                transshipmentAct.setTanker(tankerloadPosition.getTankerload().getTanker());
                transshipmentAct.setTransshipmentPoint(tankerloadPosition.getTankerload().getDeparturePoint());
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
        recalculatePositionsTonGross();
    }

    private void updateTankerAndTransshipmentPoint() {
        List<TankerloadPositionDto> tankerloadPositions = activePositionsStream()
                .map(TransshipmentActPositionDto::getTankerloadPosition)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (isSeaShipment() && !CollectionUtils.isEmpty(tankerloadPositions)
                && isSinglePositionField(TransshipmentActPositionDto::getTankerloadPosition)) {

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

            fillAvailableGeneralTankerloadPositions();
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
                .tankerId(extractField(transshipmentAct.getTanker(), TankerDto::getId))
                .transshipmentPointId(extractField(transshipmentAct.getTransshipmentPoint(), RouteNodeDto::getId))
                .planBatchId(planBatchId)
                .materialId(extractField(transshipmentAct.getMaterial(), MaterialTechnicalResourceNodeDto::getId))
                .date(transshipmentAct.getDate())
                .cargoType(transshipmentAct.getCargoType())
                .currentTankerloadPositionId(currentTankerloadPositionId)
                .readinessStatus(ReadinessStatus.COMPLETE)
                .draft(false)
                .onlyActive(true)
                .shipmentConditionId(transshipmentAct.getShipmentCondition().getId())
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

    private BigDecimal sumActivePositionAmounts() {
        return activePositionsStream()
                .map(this::getPositionVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    private BigDecimal sumActivePositionAdditionalAmountsByUom(@NonNull String uom) {
        return activePositionsStream()
                .map(pos -> findAmount(pos.getAdditionalAmounts(), uom, null))
                .filter(Objects::nonNull)
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    private AmountDto buildAmount(BigDecimal value, UomDto uom) {
        return AmountDto.builder()
                .value(value)
                .uom(uom)
                .build();
    }

    public void onGeneralRouteChangeIndicatorChange() {
        updatePositions(p -> p.setRouteChangeIndicator(routeChangeIndicator));
    }

    public boolean isApprovalStatusDisabled(ApprovalStatus approvalStatus) {
        return approvalStatus == APPROVED
                && transshipmentAct != null
                && transshipmentActService.isActDeleted(transshipmentAct)
                && !hasEverBeenIntegrated;
    }

    private boolean isNecessaryToFillPlanBatches() {
        return transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT
                && transshipmentAct.getShipmentCondition().isPipe()
                && transshipmentAct.isApproved()
                && isExistsEmptyPlanBatch();
    }

    private boolean isExistsEmptyPlanBatch() {
        boolean openedPositionWithEmptyPlanBatch = isActivePositionEditorOpened()
                && positionEditor.getPosition().getPlanBatch() == null;

        return openedPositionWithEmptyPlanBatch
                || activePositionsStream().anyMatch(p -> p.getPlanBatch() == null);
    }

    public boolean isDestinationPointRequired() {
        return transshipmentAct != null
                && transshipmentAct.getActType().isDispatch()
                && !transshipmentAct.getActType().isOutside()
                && !transshipmentAct.getShipmentCondition().isPipe()
                && transshipmentAct.isApproved()
                && transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT;
    }

    private void updateDestinationPoint() {
        if (transshipmentAct.getActType().isReceipt()) {
            transshipmentAct.setDestinationPoint(transshipmentAct.getTransshipmentPoint());
        }
    }

    public boolean isRemovable() {
        return !isApproved() && !hasLinkedDocuments || hasNewlyCreatedPosition();
    }

    private boolean hasNewlyCreatedPosition() {
        if (transshipmentAct == null) {
            return false;
        }

        return transshipmentAct.getPositions()
                .stream()
                .anyMatch(TransshipmentActPositionDto::isCopyOrNew);
    }

    public boolean canRemovePosition(TransshipmentActPositionDto position) {
        if (position == null) {
            return false;
        }

        if (position.isCopyOrNew()) {
            return true;
        }

        return !isApproved() && !hasLinkedDocuments && !position.isDeleted();
    }
}
