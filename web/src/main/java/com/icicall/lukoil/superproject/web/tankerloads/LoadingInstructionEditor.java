package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPositionWrapperService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentDto;
import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionBuyerRequirementDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionUnloadPointDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionShipmentStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionWrapper;
import com.icicall.lukoil.superproject.common.web.utils.PlanBatchVolumeUtils;
import com.icicall.lukoil.superproject.web.cargoacceptance.AvailableCargoAcceptanceTypes;
import com.icicall.lukoil.superproject.web.freightconditions.AvailableFreightConditions;
import com.icicall.lukoil.superproject.web.signingconditions.AvailableSigningConditions;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import com.icicall.lukoil.superproject.web.validation.ValidationResult;
import com.icicall.lukoil.superproject.web.validation.ValidationResultHandler;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Ajax;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractElementFieldsToCollection;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractIds;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.isFieldNull;
import static java.text.MessageFormat.format;
import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;
import static java.util.stream.Collectors.joining;

@Component
@ViewScoped
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoadingInstructionEditor {
    final LoadingInstructionCopyStrategy copyStrategy;
    final TankerloadService tankerloadService;
    final PlanBatchService planBatchService;
    final TankerloadPositionWrapperService tankerloadPositionWrapperService;
    final LoadingInstructionUnloadPointEditor unloadPointEditor;
    final AvailableFreightConditions availableFreightConditions;
    final ResourceBundle loadingInstructionsBundle;
    final ResourceBundle messagesBundle;
    final AvailableSigningConditions availableSigningConditions;
    final LoadingInstructionDocumentTypes loadingInstructionDocumentTypes;
    @Qualifier("loadingInstructionExecutives")
    final List<ResponsiblePersonDto> executives;
    @Qualifier("loadingInstructionAddressees")
    final List<ResponsiblePersonDto> addressees;
    final AvailableCargoAcceptanceTypes availableCargoAcceptanceTypes;
    final ValidationResultHandler validationResultHandler;

    @Getter
    TankerloadEditor.LoadingInstructionRow row;
    @Getter
    List<TankerloadPositionWrapper> details = new ArrayList<>();
    @Getter
    List<LoadingInstructionDocumentTypeDto> allInstructionDocumentTypes = new ArrayList<>();
    @Getter
    final List<PlanBatchDto> allAvailablePlanBatches = new ArrayList<>();
    @Getter
    boolean opened;
    int availableDocumentTypesCount;

    @Getter
    @Setter
    LoadingInstructionDto loadingInstruction;
    @Getter
    @Setter
    Integer defaultCopiesNumber;
    @Getter
    @Setter
    boolean enableRepeatNumeration;
    @Getter
    List<ResponsiblePersonDto> selectableExecutives = new ArrayList<>();
    @Getter
    List<ResponsiblePersonDto> selectableAddressees = new ArrayList<>();
    @Getter
    List<FreightConditionDto> selectableFreightConditions = new ArrayList<>();
    @Getter
    List<SigningConditionDto> selectableSigningConditions = new ArrayList<>();
    @Getter
    final List<CargoAcceptanceTypeDto> selectableCargoAcceptanceTypes = new ArrayList<>();

    ResponsiblePersonDto oldAddressee;
    ResponsiblePersonDto oldExecutive;

    public void close() {
        opened = false;
    }

    public void prepare(TankerloadEditor.LoadingInstructionRow row) {
        this.row = row;
        loadingInstruction = copyStrategy.copy(row.getLoadingInstruction());
        allInstructionDocumentTypes = loadingInstructionDocumentTypes.getAll();
        opened = true;
        defaultCopiesNumber = null;
        loadingInstruction.sortUnloadPoints();
        loadingInstruction.getBuyerRequirements()
                .sort(Comparator.comparing(LoadingInstructionBuyerRequirementDto::getNumber));
        unloadPointEditor.close();

        availableDocumentTypesCount = getAllAvailableDocumentTypes().size();
        sortDocuments();
        fillDetails();
        fillAllAvailablePlanBatches();
        fillAddressees();
        fillExecutives();
        fillFreightConditions();
        fillSigningConditions();
        fillCargoAcceptanceTypes();

        String request = "document.getElementsByClassName('loadingInstructionTabLink')[0].click();";
        Ajax.oncomplete(request);
    }

    private void sortDocuments() {
        loadingInstruction.getDocuments()
                .sort(comparing(LoadingInstructionDocumentDto::getOrdinalNumber));
    }

    private void fillExecutives() {
        selectableExecutives.clear();
        selectableExecutives.addAll(executives);

        if (loadingInstruction.getExecutive() != null && !executives.contains(loadingInstruction.getExecutive())) {

            selectableExecutives.add(loadingInstruction.getExecutive());
            oldExecutive = loadingInstruction.getExecutive();
            ToastAssistant.showInfo(messagesBundle.getString("executiveDataWasChanged"));
        }
    }

    private void fillFreightConditions() {
        selectableFreightConditions.clear();
        selectableFreightConditions.addAll(availableFreightConditions.getValues());

        if (loadingInstruction.getFreightCondition() != null
                && !availableFreightConditions.getValues().contains(loadingInstruction.getFreightCondition())) {

            selectableFreightConditions.add(loadingInstruction.getFreightCondition());
            ToastAssistant.showInfo(messagesBundle.getString("freightConditionsWasChanged"));
        }
    }

    private void fillSigningConditions() {
        selectableSigningConditions.clear();
        selectableSigningConditions.addAll(availableSigningConditions.getValues());

        if (loadingInstruction.getSigningCondition() != null
                && !availableSigningConditions.getValues().contains(loadingInstruction.getSigningCondition())) {

            selectableSigningConditions.add(loadingInstruction.getSigningCondition());
            ToastAssistant.showInfo(messagesBundle.getString("signingConditionsWereChanged"));
        }
    }

    public boolean isExecutiveUnavailable(ResponsiblePersonDto executive) {
        return Objects.equals(executive, oldExecutive);
    }

    private void fillCargoAcceptanceTypes() {
        selectableCargoAcceptanceTypes.clear();
        selectableCargoAcceptanceTypes.addAll(availableCargoAcceptanceTypes.getValues());

        if (loadingInstruction.getCargoAcceptanceType() != null
                && !availableCargoAcceptanceTypes.getValues().contains(loadingInstruction.getCargoAcceptanceType())) {

            selectableCargoAcceptanceTypes.add(loadingInstruction.getCargoAcceptanceType());
            ToastAssistant.showInfo(messagesBundle.getString("cargoAcceptanceTypeDataWasChanged"));
        }
    }

    private void fillDetails() {
        details.clear();

        details.addAll(tankerloadPositionWrapperService.wrapPositions(
                row.getLoadingInstruction().getTankerload().getTankerloadPositions()
                        .stream()
                        .filter(p -> p.isAssociatedWithBuyer(row.getBuyer()))
                        .collect(Collectors.toList())));

        boolean needToFillBlNumbers = details.stream()
                .map(TankerloadPositionWrapper::getTankerloadPosition)
                .map(TankerloadPositionDto::getBillOfLadingPlanNumber)
                .allMatch(Objects::isNull);

        // Запускаем расчет только в случае, если у всех позиций в таблице пустой предварительный номер коносамента.
        if (needToFillBlNumbers) {
            val groups = new ArrayList<>(details.stream()
                    .map(TankerloadPositionWrapper::getTankerloadPosition)
                    .collect(Collectors.groupingBy(dto -> Arrays.asList(
                            dto.getPlanBatch().getProducer(),
                            dto.getPlanBatch().getPurchaseContract(),
                            dto.getPlanBatch().getSalesContract())))
                    .values());

            for (List<TankerloadPositionDto> group : groups) {
                details.stream()
                        .map(TankerloadPositionWrapper::getTankerloadPosition)
                        .filter(group::contains)
                        .forEach(d -> d.setBillOfLadingPlanNumber(groups.indexOf(group) + 1));
            }
        }

        List<PlanBatchDto> planBatches = details.stream()
                .map(TankerloadPositionWrapper::getTankerloadPosition)
                .map(TankerloadPositionDto::getPlanBatch)
                .toList();

        fillGostVolume(planBatches);

        details.sort(comparing((TankerloadPositionWrapper wrapper) ->
                        wrapper.getTankerloadPosition().getBillOfLadingPlanNumber(), nullsLast(Integer::compareTo))
                .thenComparing(wrapper -> wrapper.getTankerloadPosition().isBalance())
                .thenComparing(wrapper -> {
                    TankerloadPositionDto position = wrapper.getTankerloadPosition();
                    return extractField(
                            position.getPlanBatch().getShippingDocument(),
                            ShippingDocumentDto::getRouteTelegramNumber);
                }, nullsLast(naturalOrder())));
    }

    private void fillAddressees() {
        selectableAddressees.clear();
        selectableAddressees.addAll(addressees);

        if (loadingInstruction.getAddressee() != null && !addressees.contains(loadingInstruction.getAddressee())) {

            selectableAddressees.add(loadingInstruction.getAddressee());
            oldAddressee = loadingInstruction.getAddressee();
            ToastAssistant.showInfo(messagesBundle.getString("addresseeDataWasChanged"));
        }
    }

    public boolean isAddresseeUnavailable(ResponsiblePersonDto addressee) {
        return Objects.equals(addressee, oldAddressee);
    }

    public void fillAllAvailablePlanBatches() {
        allAvailablePlanBatches.clear();
        allAvailablePlanBatches.addAll(tankerloadService.getAllAvailableForAddingPlanBatches(loadingInstruction));
    }

    private void fillGostVolume(Collection<PlanBatchDto> planBatches) {
        Map<Integer, BigDecimal> shippedGostVolumeMap = planBatchService.getShippedGostVolume(extractIds(planBatches));
        planBatches.forEach(p -> p.setShippedGostVolume(shippedGostVolumeMap.get(p.getId())));
    }

    private ValidationResult validate() {
        List<String> warningMessages = new ArrayList<>();

        if (!details.isEmpty()) {
            List<TankerloadPositionDto> balanceDetails = details.stream()
                    .map(TankerloadPositionWrapper::getTankerloadPosition)
                    .filter(TankerloadPositionDto::isBalance)
                    .collect(Collectors.toList());

            if (balanceDetails.size() > 1) {
                return ValidationResult.buildFailureValidationResult("onlyOneRouteTelegramMayBeBalance");
            }

            Optional<TankerloadPositionDto> balancedDetailOpt = balanceDetails.stream()
                    .findFirst();

            if (balancedDetailOpt.isPresent()) {
                TankerloadPositionDto balanceDetail = balancedDetailOpt.get();
                boolean hasInvalidBlNumber = details.stream()
                        .map(TankerloadPositionWrapper::getTankerloadPosition)
                        .filter(d -> !d.isBalance() && !d.isDeleted())
                        .anyMatch(d -> d.getBillOfLadingPlanNumber() > balanceDetail.getBillOfLadingPlanNumber());

                if (hasInvalidBlNumber) {
                    return ValidationResult.buildFailureValidationResult(
                            "balanceRouteTelegramCanOnlyBeInLastBillOfLading");
                }
            } else {
                warningMessages.add("balanceRouteTelegramNotSpecified");
            }
        }

        if (unloadPointEditor.isOpened()) {
            return ValidationResult.buildFailureValidationResult("saveUnloadPointBeforeParent");
        }

        if (loadingInstruction.getExecutive() != null
                && (isFieldNull(loadingInstruction.getExecutive(), ResponsiblePersonDto::getCompany)
                    || isFieldNull(loadingInstruction.getExecutive().getCompany(), CounterpartyDto::getEnglishName)
                    || isFieldNull(loadingInstruction.getExecutive(), ResponsiblePersonDto::getEnglishName)
                    || isFieldNull(loadingInstruction.getExecutive(), ResponsiblePersonDto::getEnglishLastName)
                    || isFieldNull(loadingInstruction.getExecutive(), ResponsiblePersonDto::getEnglishPost)
                    || isFieldNull(loadingInstruction.getExecutive(), ResponsiblePersonDto::getEmail)
                    || isFieldNull(loadingInstruction.getExecutive(), ResponsiblePersonDto::getPhone))) {

            return ValidationResult.buildFailureValidationResult("needToFillExecutiveData");
        }

        if (loadingInstruction.getAddressee() != null
                && (isFieldNull(loadingInstruction.getAddressee(), ResponsiblePersonDto::getCompany)
                    || isFieldNull(loadingInstruction.getAddressee().getCompany(), CounterpartyDto::getEnglishName)
                    || isFieldNull(loadingInstruction.getAddressee(), ResponsiblePersonDto::getEnglishName)
                    || isFieldNull(loadingInstruction.getAddressee(), ResponsiblePersonDto::getEnglishLastName)
                    || isFieldNull(loadingInstruction.getAddressee(), ResponsiblePersonDto::getReferName))) {

            return ValidationResult.buildFailureValidationResult("needToFillAddresseeData");
        }

        if (!loadingInstruction.getUnloadPoints().isEmpty()) {

            if (isAnyUnloadPointBlNumberMatchPredicate(Objects::isNull)
                    && loadingInstruction.getUnloadPoints().size() > 1) {

                return ValidationResult.buildFailureValidationResult(
                        "billOfLadingNumberMustBeIndicatedToAllUnloadingPoints");
            }

            if (isAnyUnloadPointBlNumberMatchPredicate(Objects::nonNull)) {

                if (!isAllBillOfLadingsHasSingleUnloadPoint()) {
                    return ValidationResult.buildFailureValidationResult("needToSpecifyUnloadPointForAllBillOfLadings");
                }

                if (!isAllUnloadPointsHasBillOfLading()) {
                    return ValidationResult.buildFailureValidationResult("billOfLadingForUnloadingPointWasNotFound");
                }
            }
        }

        if (!CollectionUtils.isEmpty(warningMessages)) {
            return ValidationResult.buildWarningValidationResult(warningMessages);
        }

        return ValidationResult.buildSuccessValidationResult();
    }

    private boolean isAnyUnloadPointBlNumberMatchPredicate(Predicate<Integer> predicate) {
        return getUnloadPointBlNumbersStream()
                .anyMatch(predicate);
    }

    public boolean isSaveButtonDisabled() {
        return loadingInstruction != null
                && ((loadingInstruction.getCargoAcceptanceType() != null
                        && !loadingInstruction.getCargoAcceptanceType().isActive())
                    || (loadingInstruction.getFreightCondition() != null
                        && !loadingInstruction.getFreightCondition().isActive())
                    || (loadingInstruction.getSigningCondition() != null
                        && !loadingInstruction.getSigningCondition().isActive()));
    }

    private boolean isAllBillOfLadingsHasSingleUnloadPoint() {
        return getDetailBlNumbersStream()
                .distinct()
                .allMatch(this::hasSingleUnloadPointForBillOfLading);
    }

    private boolean hasSingleUnloadPointForBillOfLading(Integer billOfLadingNumber) {
        return getUnloadPointBlNumbersStream()
                .filter(Objects::nonNull)
                .filter(billOfLadingNumber::equals)
                .count() == 1;
    }

    private boolean isAllUnloadPointsHasBillOfLading() {
        var billOfLadingNumbers = getDetailBlNumbersStream()
                .collect(Collectors.toList());

        return getUnloadPointBlNumbersStream()
                .allMatch(billOfLadingNumbers::contains);
    }

    private Stream<Integer> getDetailBlNumbersStream() {
        return details.stream()
                .map(TankerloadPositionWrapper::getTankerloadPosition)
                .filter(p -> !p.isDeleted())
                .map(TankerloadPositionDto::getBillOfLadingPlanNumber);
    }

    private Stream<Integer> getUnloadPointBlNumbersStream() {
        return loadingInstruction.getUnloadPoints()
                .stream()
                .map(LoadingInstructionUnloadPointDto::getBillOfLadingNumber);
    }

    public void save() {
        var validationResult = validate();
        validationResultHandler.handle(validationResult);

        if (validationResult.isFailure()) {
            return;
        }

        details.forEach(d -> d.getTankerloadPosition().setLoadingInstruction(loadingInstruction));

        TankerloadDto tankerload = loadingInstruction.getTankerload();
        List<LoadingInstructionDto> loadingInstructions = tankerload.getLoadingInstructions();

        saveTankerloadPositions();

        loadingInstructions.remove(loadingInstruction);
        loadingInstructions.add(loadingInstruction);

        row.setLoadingInstruction(loadingInstruction);

        Ajax.oncomplete("closeLoadingInstructionEditor()");
    }

    private void saveTankerloadPositions() {
        List<TankerloadPositionDto> positions = extractElementFieldsToCollection(
                details, TankerloadPositionWrapper::getTankerloadPosition, ArrayList::new);
        this.loadingInstruction.getTankerload().getTankerloadPositions()
                .removeIf(positions::contains);
        this.loadingInstruction.getTankerload().getTankerloadPositions().addAll(positions);
    }

    public String getRowStyleClass(TankerloadPositionDto position) {
        if (position.isDeleted()) {
            return "deleted";
        }

        return position.getLoadingInstruction() == null
                ? "unlinked-row"
                : "";
    }

    public LoadingInstructionUnloadPointDto createUnloadPoint() {
        return LoadingInstructionUnloadPointDto.builder()
                .id(UUID.randomUUID())
                .build();
    }

    public void removeUnloadPoint(LoadingInstructionUnloadPointDto loadingInstructionUnloadPoint) {
        loadingInstruction.getUnloadPoints()
                .remove(loadingInstructionUnloadPoint);
    }

    public void createEmptyDocument() {
        availableDocumentTypesCount--;
        getAllAvailableDocumentTypes()
                .stream()
                .findFirst()
                .ifPresent(document -> loadingInstruction.getDocuments().add(
                        LoadingInstructionDocumentDto.builder()
                                .id(UUID.randomUUID())
                                .originalsNumber(document.getDefaultOriginalsNumber())
                                .copiesNumber(defaultCopiesNumber != null
                                        ? defaultCopiesNumber
                                        : document.getDefaultCopiesNumber())
                                .ordinalNumber((short) loadingInstruction.getDocuments().size())
                                .build()));
    }

    public void createBuyerRequirement() {
        List<LoadingInstructionBuyerRequirementDto> buyerRequirements = loadingInstruction.getBuyerRequirements();

        buyerRequirements.add(LoadingInstructionBuyerRequirementDto.builder()
                        .id(UUID.randomUUID())
                        .number(buyerRequirements.size() + 1)
                        .build());
    }

    public void removeDocument(LoadingInstructionDocumentDto loadingInstructionDocument) {
        availableDocumentTypesCount++;
        loadingInstruction.getDocuments()
                .remove(loadingInstructionDocument);
    }

    public void removeBuyerRequirement(LoadingInstructionBuyerRequirementDto buyerRequirement) {
        loadingInstruction.getBuyerRequirements()
                .remove(buyerRequirement);
    }

    public List<LoadingInstructionDocumentTypeDto> getAllAvailableDocumentTypes() {
        List<LoadingInstructionDocumentTypeDto> existingTypes = loadingInstruction.getDocuments()
                .stream()
                .map(LoadingInstructionDocumentDto::getLoadingInstructionDocumentType)
                .collect(Collectors.toList());

        return allInstructionDocumentTypes.stream()
                .filter(p -> !existingTypes.contains(p) && p.isActivity() && !p.isBinding())
                .collect(Collectors.toList());
    }

    public BigDecimal getTotalQuantity() {
        return details.stream()
                .map(TankerloadPositionWrapper::getTankerloadPosition)
                .filter(p -> !p.isDeleted())
                .map(TankerloadPositionDto::getNetVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getTotalCount() {
        return details.stream()
                .map(TankerloadPositionWrapper::getTankerloadPosition)
                .filter(p -> !p.isDeleted())
                .count();
    }

    public void createEmptyDetail() {
        details.add(new TankerloadPositionWrapper(TankerloadPositionDto.builder()
                .billOfLadingPlanNumber(getNextDetailNumber())
                .loadingInstruction(loadingInstruction)
                .tankerload(loadingInstruction.getTankerload())
                .tankerloadPositionShipmentStatus(TankerloadPositionShipmentStatus.UNSPECIFIED)
                .build(), true, true, true));
    }

    public void removeDetail(TankerloadPositionWrapper detail) {
        if (detail.isNewPosition()) {
            details.remove(detail);
            return;
        }

        detail.deletePosition();
    }

    private Integer getNextDetailNumber() {
        return details.stream()
                .map(TankerloadPositionWrapper::getTankerloadPosition)
                .filter(p -> !p.isDeleted())
                .map(TankerloadPositionDto::getBillOfLadingPlanNumber)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .map(n -> enableRepeatNumeration ? n : n + 1)
                .orElse(1);
    }

    public String getPlanBatchFormattedValue(PlanBatchDto planBatch) {
        if (planBatch.getShippingDocument() != null
                && StringUtils.hasText(planBatch.getShippingDocument().getRouteTelegramNumber())) {

            final String quantityPattern = "#,##0.####";
            ShippingDocumentDto shippingDocument = planBatch.getShippingDocument();
            BigDecimal shippedGostLeftVolume = PlanBatchVolumeUtils.buildGostLeftVolume(planBatch);

            if (shippingDocument.getRouteTelegramDate() == null) {
                return MessageFormat.format(
                        loadingInstructionsBundle.getString("planBatchLabelWithoutRouteTelegramDate"),
                        shippingDocument.getRouteTelegramNumber(),
                        FormatUtils.formatDecimalValue(quantityPattern, shippingDocument.getQuantityIn()),
                        FormatUtils.formatDecimalValue(quantityPattern, shippedGostLeftVolume));
            }

            return MessageFormat.format(loadingInstructionsBundle.getString("planBatchLabel"),
                    shippingDocument.getRouteTelegramNumber(),
                    DateUtils.getDateFormatter().format(shippingDocument.getRouteTelegramDate()),
                    FormatUtils.formatDecimalValue(quantityPattern, shippingDocument.getQuantityIn()),
                    FormatUtils.formatDecimalValue(quantityPattern, shippedGostLeftVolume));
        }

        return planBatch.getId().toString();
    }

    public boolean isExistingPosition(TankerloadPositionDto tankerloadPosition) {
        return loadingInstruction.getTankerload().getTankerloadPositions()
                .contains(tankerloadPosition);
    }

    public void onPlanBatchChange(TankerloadPositionDto detail) {
        detail.setNetVolume(PlanBatchVolumeUtils.buildGostLeftVolume(detail.getPlanBatch()));
        detail.setMaterial(detail.getPlanBatch().getMaterial());

        if (detail.getPlanBatch().getCargoType() == CargoType.OIL) {
            detail.setSalesContract(detail.getPlanBatch().getSalesContract());
        }

        displayWarningIfSalesContractInPlanBatchDifferent(detail);
    }

    private void displayWarningIfSalesContractInPlanBatchDifferent(TankerloadPositionDto detail) {
        PlanBatchDto planBatch = detail.getPlanBatch();

        Set<Integer> linkedPlanBatchesWithDifferentSalesContract = details.stream()
                .map(TankerloadPositionWrapper::getTankerloadPosition)
                .filter(tp -> !tp.isDeleted() && !tp.equals(detail))
                .map(TankerloadPositionDto::getPlanBatch)
                .filter(Objects::nonNull)
                .filter(pb -> !planBatch.equals(pb)
                        && !pb.isDeleted()
                        && !Objects.equals(planBatch.getSalesContract(), pb.getSalesContract()))
                .map(PlanBatchDto::getId)
                .collect(Collectors.toCollection(TreeSet::new));

        if (!CollectionUtils.isEmpty(linkedPlanBatchesWithDifferentSalesContract)) {
            val formattedPlanBatchIds = linkedPlanBatchesWithDifferentSalesContract.stream()
                    .map(String::valueOf)
                    .collect(joining(", "));

            ToastAssistant.showInfo(
                    format(messagesBundle.getString(
                            "specifiedContractInPlanBatchDoesntMatchWithPlanBatchesFromRelatedTankerload"),
                            planBatch.getId().toString(), formattedPlanBatchIds)
            );
        }
    }

    public void onDefaultCopiesNumberChange() {
        if (defaultCopiesNumber != null) {
            this.loadingInstruction.getDocuments()
                    .forEach(d -> d.setCopiesNumber(defaultCopiesNumber));
        }
    }

    public boolean canAddLoadingInstructionDocumentType() {
        return availableDocumentTypesCount > 0;
    }
}
