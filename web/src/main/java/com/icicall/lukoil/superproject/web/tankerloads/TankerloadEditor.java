package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.LoadType;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionUnloadPointDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadCommentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.cargoacceptance.AvailableCargoAcceptanceTypes;
import com.icicall.lukoil.superproject.web.freightconditions.AvailableFreightConditions;
import com.icicall.lukoil.superproject.web.shipmentconditions.ShipmentConditions;
import com.icicall.lukoil.superproject.web.signingconditions.AvailableSigningConditions;
import com.icicall.lukoil.superproject.web.summary.SummaryInfo;
import com.icicall.lukoil.superproject.web.transshipmentacttypes.TransshipmentActTypes;
import com.icicall.lukoil.superproject.web.uoms.Uoms;
import com.icicall.lukoil.superproject.web.uploads.UploadDocumentManager;
import com.icicall.lukoil.superproject.web.utils.AmountUtils;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Ajax;
import org.omnifaces.util.Faces;
import org.omnifaces.util.Messages;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankerloadEditor implements EditorController<TankerloadDto> {
    final ShipmentConditions shipmentConditions;
    final TransshipmentActTypes transshipmentActTypes;
    final TankerloadService tankerloadService;
    final TransshipmentActService transshipmentActService;
    final MaterialTechnicalResourceNodeService mtrNodeService;
    final UserService userService;
    final Uoms uoms;
    final User user;
    final LoadingInstructionEditor loadingInstructionEditor;
    final AvailableSigningConditions availableSigningConditions;
    final UploadDocumentManager uploadDocumentManager;
    final ResourceBundle applicationBundle;
    final ResourceBundle messagesBundle;
    final ResourceBundle loadingInstructionsBundle;
    final LoadingInstructionDocumentTypes loadingInstructionDocumentTypes;
    final AvailableFreightConditions availableFreightConditions;
    final AvailableCargoAcceptanceTypes availableCargoAcceptanceTypes;
    @Qualifier("loadingInstructionExecutives")
    final List<ResponsiblePersonDto> executives;
    @Qualifier("loadingInstructionAddressees")
    final List<ResponsiblePersonDto> addressees;

    @Getter
    TankerloadDto tankerload;

    @Getter
    List<RelatedShipment> relatedShipments = new ArrayList<>();
    @Getter
    List<LoadingInstructionRow> loadingInstructionsRows = new ArrayList<>();
    @Getter
    LocalDate actualLoadingDate;

    @Getter
    @Setter
    BigDecimal plannedGrossLoadingVolumeTon;

    @Getter
    @Setter
    BigDecimal plannedNetLoadingVolumeTon;

    @Getter
    LoadingStatus loadingStatus = LoadingStatus.AWAITING;

    @Getter
    @Setter
    Integer activeTabIndex;

    @Getter
    boolean isReadinessStatusDisabled;

    @Getter
    ActualLoadingInfo actualLoadingInfo = new ActualLoadingInfo();

    User userWithEnclosedInformation;

    @Override
    public void prepare(TankerloadDto tankerload) {
        this.tankerload = tankerload;
        activeTabIndex = 0;
        loadingInstructionEditor.close();
        userWithEnclosedInformation = userService.build(user.getId(), true);
        isReadinessStatusDisabled = tankerload.getId() != null && tankerload.isComplete();

        fillActualLoadingData();
        fillVolumes();
        fillRelatedShipments();
        fillLoadingInstructionsTable();
        fillUploadDocuments();
    }

    @Override
    public void save() {
        saveVolumes();
        if (tankerload.getCargoType() == CargoType.OIL) {
            saveLoadingInstructions();
        }

        processPositions();
        var actsToSave = processOutsideActs();

        RequestResult<TankerloadDto> result = tankerloadService.save(tankerload,
                actsToSave,
                userWithEnclosedInformation.getEnclosedInformation().getCompanyId());

        if (result.isFailure()) {
            val messages = Objects.requireNonNullElse(result.getMessages(), List.<String>of())
                    .stream()
                    .filter(org.springframework.util.StringUtils::hasText)
                    .collect(Collectors.joining(LINE_BREAK));
            ToastAssistant.showError(messagesBundle.getString(messages));
            Messages.addGlobalError(messages);
        }

        if (tankerload.getCargoType() == CargoType.OIL_PRODUCT) {
            uploadDocumentManager.saveWithEntityId(result.getEntity().getId());
        }
    }

    private void fillActualLoadingData() {
        actualLoadingDate = null;
        loadingStatus = LoadingStatus.AWAITING;

        if (tankerload.getId() == null) {
            return;
        }

        tankerloadService.getActualLoadingData(tankerload.getId())
                .ifPresent(actualLoadingData -> {
                    actualLoadingDate = actualLoadingData.getActualLoadingDate();
                    loadingStatus = actualLoadingData.getLoadingStatus();
                });
    }

    private void fillVolumes() {
        plannedGrossLoadingVolumeTon = AmountUtils.getVolumeByUomKsssCode(tankerload.getPlannedGrossLoadingVolume(),
                KsssCodeConstants.Uom.TON);
        plannedNetLoadingVolumeTon = AmountUtils.getVolumeByUomKsssCode(tankerload.getPlannedNetLoadingVolume(),
                KsssCodeConstants.Uom.TON);
    }

    private void fillRelatedShipments() {
        relatedShipments = tankerload.getTankerloadPositions()
                .stream()
                .map(p -> new RelatedShipment(p,
                        resolveTransshipmentActs(p.getId()),
                        tankerload.getCargoType()))
                .sorted(Comparator.comparing(RelatedShipment::isManualRow))
                .collect(Collectors.toCollection(ArrayList::new));

        recalculateActualLoadingInfo();
    }

    public void createEmptyTankerloadComment() {
        tankerload.getTankerloadComments()
                .add(0, new TankerloadCommentDto());
    }

    public void removeTankerloadComment(TankerloadCommentDto tankerloadComment) {
        tankerload.getTankerloadComments()
                .remove(tankerloadComment);
    }

    private List<TransshipmentActDto> resolveTransshipmentActs(UUID tankerloadPositionId) {
        val acts = transshipmentActService.getActsByTankerloadPositionId(tankerloadPositionId);

        return acts.isEmpty()
                ? List.of(generateManualTransshipmentAct())
                : acts;
    }

    public void onTableBuyerChange(LoadingInstructionRow row) {
        if (loadingInstructionsRows.stream()
                .map(LoadingInstructionRow::getBuyer)
                .filter(b -> b.equals(row.getBuyer()))
                .count() > 1) {
            ToastAssistant.showError(messagesBundle.getString("buyerHasAlreadyBeenSpecified"));
            row.setBuyer(null);
        }
    }

    public void onTankerChange() {
        tankerload.setTankerFlag(extractField(tankerload.getTanker(), TankerDto::getFlag));
    }

    private void fillLoadingInstructionsTable() {
        loadingInstructionsRows.clear();

        if (tankerload.getCargoType() == CargoType.OIL) {
            List<CounterpartyDto> uniqueSortedBuyers = tankerload.getTankerloadPositions()
                    .stream()
                    .filter(p -> !p.isDeleted())
                    .map(TankerloadPositionDto::getPlanBatch)
                    .filter(Objects::nonNull)
                    .filter(PlanBatchDto::isCommissionOilPlanBatch)
                    .filter(pb -> pb.getReadinessStatus() == ReadinessStatus.COMPLETE)
                    .map(PlanBatchDto::getCustomer)
                    .collect(Collectors.groupingBy(
                            Function.identity(),
                            Collectors.counting()
                    ))
                    .entrySet().stream()
                    .sorted(Map.Entry.<CounterpartyDto, Long>comparingByValue().reversed())
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

            uniqueSortedBuyers.forEach(b -> {
                LoadingInstructionDto loadingInstruction = tankerload.getLoadingInstructions()
                        .stream()
                        .filter(li -> li.getCustomer().equals(b))
                        .findFirst()
                        .orElse(null);

                loadingInstructionsRows.add(new LoadingInstructionRow(b, loadingInstruction));
            });

            tankerload.getLoadingInstructions().stream()
                    .filter(li -> !uniqueSortedBuyers.contains(li.getCustomer()))
                    .forEach(li -> loadingInstructionsRows.add(
                            new LoadingInstructionRow(li.getCustomer(), li)));
        }
    }

    private void fillUploadDocuments() {
        if (tankerload.getCargoType() == CargoType.OIL_PRODUCT && tankerload.getId() != null) {
            uploadDocumentManager.init(tankerload.getId());
        } else {
            uploadDocumentManager.clearUploadDocuments();
        }
    }

    private void saveVolumes() {
        UomDto uomTon = uoms.getByCode(KsssCodeConstants.Uom.TON);

        tankerload.setPlannedGrossLoadingVolume(buildAmount(plannedGrossLoadingVolumeTon, uomTon));
        tankerload.setPlannedNetLoadingVolume(buildAmount(plannedNetLoadingVolumeTon, uomTon));
    }

    private void saveLoadingInstructions() {
        List<LoadingInstructionDto> loadingInstructions = loadingInstructionsRows
                .stream()
                .map(LoadingInstructionRow::getLoadingInstruction)
                .filter(Objects::nonNull)
                .peek(l -> l.setTankerload(tankerload))
                .collect(Collectors.toList());

        tankerload.setLoadingInstructions(loadingInstructions);

        updateUnloadPoint();
    }

    private void updateUnloadPoint() {
        if (isSingleUnloadPoint()) {
            var unloadPoint = getUnloadPointsStream()
                    .filter(Objects::nonNull)
                    .findFirst()
                    .orElse(null);

            tankerload.setUnloadPoint(unloadPoint);
        }
    }

    private boolean isSingleUnloadPoint() {
        return getUnloadPointsStream()
                .distinct()
                .count() == 1;
    }

    private Stream<UnloadPointDto> getUnloadPointsStream() {
        return tankerload.getLoadingInstructions()
                .stream()
                .flatMap(li -> li.getUnloadPoints().stream())
                .map(LoadingInstructionUnloadPointDto::getUnloadPoint);
    }

    private void processPositions() {
        var manualPositions = getManualRowsStream()
                .map(RelatedShipment::getTankerloadPosition)
                .collect(Collectors.toSet());

        // Добавляем в список позиций ТН новые вручную созданные позиции
        manualPositions.stream()
                .filter(p -> !tankerload.getTankerloadPositions().contains(p))
                .forEach(p -> tankerload.getTankerloadPositions().add(p));

        // Убираем из списка позиций ТН ручные строки, если они были удалены
        tankerload.getTankerloadPositions()
                .removeIf(p -> !manualPositions.contains(p) && p.getPlanBatch() == null);

        // Отвязка от позиций ТН удаленных погрузочных инструкций
        tankerload.getTankerloadPositions()
                .stream()
                .filter(p -> !tankerload.getLoadingInstructions().contains(p.getLoadingInstruction()))
                .forEach(p -> p.setLoadingInstruction(null));
    }

    /**
     * Метод для создания и редактирования сторонних актов. <br>
     * При создании, если заполнены все необходимые поля, в акт "заглушку" добавляется позиция,
     * наличие которой говорит о необходимости реального сохранения акта.
     * @return Список сохраняемых сторонних актов.
     */
    private List<TransshipmentActDto> processOutsideActs() {
        List<TransshipmentActDto> actsToSave = new ArrayList<>();

        getManualRowsStream()
                .filter(RelatedShipment::isOnlyOneOutsideAct)
                .forEach(rs -> {
                    TransshipmentActDto masterTransshipmentAct = rs.masterTransshipmentAct;

                    masterTransshipmentAct.setMaterial(rs.tankerloadPosition.getMaterial());

                    if (masterTransshipmentAct.getPositions().isEmpty()) {
                        createTransshipmentActPosition(rs)
                                .ifPresent(p -> masterTransshipmentAct.getPositions().add(p));
                    }

                    if (!CollectionUtils.isEmpty(masterTransshipmentAct.getPositions())) {
                        saveShippedVolumes(rs);
                        actsToSave.add(masterTransshipmentAct);
                    }
                });

        return actsToSave;
    }

    private Stream<RelatedShipment> getManualRowsStream() {
        return relatedShipments.stream()
                .filter(RelatedShipment::isManualRow);
    }

    private Optional<TransshipmentActPositionDto> createTransshipmentActPosition(RelatedShipment relatedShipment) {
        if (relatedShipment.masterTransshipmentAct.getNumber() != null
                && relatedShipment.masterTransshipmentAct.getDate() != null
                && relatedShipment.shippedNet != null) {

            return Optional.of(TransshipmentActPositionDto.builder()
                    .transshipmentAct(relatedShipment.masterTransshipmentAct)
                    .tankerloadPosition(relatedShipment.tankerloadPosition)
                    .build());
        }
        return Optional.empty();
    }

    public void onTabChange() {
        if (isLoadingInstructionTab()
                && tankerload.getCargoType() == CargoType.OIL) {

            validateDraftPlanBatches();
        }
    }

    private boolean isLoadingInstructionTab() {
        return activeTabIndex != null
                && activeTabIndex == 1;
    }

    private void validateDraftPlanBatches() {
        String draftPlanBatches = tankerload.getTankerloadPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .map(TankerloadPositionDto::getPlanBatch)
                .filter(Objects::nonNull)
                .filter(p -> p.getReadinessStatus() == ReadinessStatus.DRAFT)
                .map(PlanBatchDto::getId)
                .map(Objects::toString)
                .collect(Collectors.joining(", "));

        if (!StringUtils.isBlank(draftPlanBatches)) {
            ToastAssistant.showInfo(MessageFormat.format(
                    messagesBundle.getString("linkedPlanBatchesWithDraftStatusWillNotBeIncludedInTheInstructions"),
                    draftPlanBatches));
        }
    }

    public void validate() {
        if (loadingInstructionEditor.isOpened()) {
            ToastAssistant.showError(messagesBundle.getString("saveLoadingInstructionBeforeParent"));
            Faces.validationFailed();
        }

        if (tankerload.getCargoType() == CargoType.OIL
                && !allLoadingInstructionsFilledWith(LoadingInstructionDto::getAddressee)) {

            ToastAssistant.showError(messagesBundle.getString("needToFillAddresseesInAllLoadingInstructions"));
            Faces.validationFailed();
        }

        if (tankerload.getCargoType() == CargoType.OIL
                && !allLoadingInstructionsFilledWith(LoadingInstructionDto::getExecutive)) {

            ToastAssistant.showError(messagesBundle.getString("needToFillExecutivesInAllLoadingInstructions"));
            Faces.validationFailed();
        }

        if (tankerload.getShippingDateSince() != null && tankerload.getShippingDateTill() != null
                && tankerload.getShippingDateSince().isAfter(tankerload.getShippingDateTill())) {

            ToastAssistant.showError(messagesBundle.getString("shippingDateTillCannotBeLessThanShippingDateSince"));
            Faces.validationFailed();
        }

        if (tankerload.getPlanBatchSince().isAfter(tankerload.getPlanBatchTill())) {
            ToastAssistant.showError(messagesBundle.getString("planBatchTillCannotBeLessThanPlanBatchSince"));
            Faces.validationFailed();
        }

        List<RelatedShipment> manualShipments = relatedShipments.stream()
                .filter(RelatedShipment::isManualRow)
                .collect(Collectors.toList());

        List<String> emptyFieldNames = new ArrayList<>();
        for (RelatedShipment shipment : manualShipments) {

            if (shipment.masterTransshipmentAct.getNumber() == null) {
                emptyFieldNames.add(applicationBundle.getString("billOfLadingNumber"));
            }

            if (shipment.masterTransshipmentAct.getDate() == null) {
                emptyFieldNames.add(applicationBundle.getString("billOfLadingDate"));
            }

            if (shipment.shippedNet == null) {
                emptyFieldNames.add(applicationBundle.getString("actualNetLoadingMass"));
            }

            // Проверка на то, что все поля заполнены, либо поля не заполнены
            if (!emptyFieldNames.isEmpty() && emptyFieldNames.size() < 3) {
                String errorMessage = messagesBundle.getString("fillFieldsToEnterFact");
                ToastAssistant.showError(MessageFormat.format(errorMessage, String.join(", ", emptyFieldNames)));
                Faces.validationFailed();
                break;
            }
            emptyFieldNames.clear();
        }

        boolean massGrossLighterThanMassNet = manualShipments.stream()
                .anyMatch(s -> s.shippedNet != null
                        && s.shippedGross != null
                        && s.shippedGross.compareTo(s.shippedNet) < 0);

        if (massGrossLighterThanMassNet) {
            ToastAssistant.showError(messagesBundle.getString("massGrossFactIsLighterThanNetMassFact"));
            Faces.validationFailed();
        }
    }

    private boolean allLoadingInstructionsFilledWith(
            Function<LoadingInstructionDto, ResponsiblePersonDto> fieldExtractor) {

        if (loadingInstructionsRows.isEmpty()) {
            return true;

        } else {
            return loadingInstructionsRows.stream()
                    .map(LoadingInstructionRow::getLoadingInstruction)
                    .filter(Objects::nonNull)
                    .map(fieldExtractor)
                    .allMatch(Objects::nonNull);
        }
    }

    private void saveShippedVolumes(RelatedShipment relatedShipment) {
        var transshipmentAct = relatedShipment.getMasterTransshipmentAct();
        var transshipmentActPosition = transshipmentAct.getPositions().get(0);

        transshipmentAct.getAdditionalAmounts()
                .clear();
        transshipmentActPosition.getAdditionalAmounts()
                .clear();

        if (relatedShipment.shippedNet != null) {
            UomDto uom = uoms.getByCode(KsssCodeConstants.Uom.TON);
            AmountDto amount = AmountDto.builder()
                    .value(relatedShipment.shippedNet)
                    .uom(uom)
                    .build();

            transshipmentActPosition.setAmount(amount);
            transshipmentAct.setAmount(amount);
        }

        if (relatedShipment.shippedGross != null) {
            UomDto uom = uoms.getByCode(KsssCodeConstants.Uom.TON_GROSS);
            AmountDto amount = AmountDto.builder()
                    .value(relatedShipment.shippedGross)
                    .uom(uom)
                    .build();

            transshipmentActPosition.getAdditionalAmounts()
                    .add(amount);
            transshipmentAct.getAdditionalAmounts()
                    .add(amount);
        }

        if (relatedShipment.shippedBarrels != null) {
            UomDto uom = uoms.getByCode(KsssCodeConstants.Uom.BARREL);
            AmountDto amount = AmountDto.builder()
                    .value(relatedShipment.shippedBarrels)
                    .uom(uom)
                    .build();

            transshipmentActPosition.getAdditionalAmounts()
                    .add(amount);
            transshipmentAct.getAdditionalAmounts()
                    .add(amount);
        }
    }

    public void recalculateActualLoadingInfo() {
        var items = relatedShipments.stream()
                .filter(rs -> !rs.getTankerloadPosition().isDeleted());

        actualLoadingInfo.recalculate(items);
    }

    private AmountDto buildAmount(BigDecimal volume, UomDto uom) {
        if (volume == null) {
            return null;
        }

        return AmountDto.builder()
                .value(volume)
                .uom(uom)
                .build();
    }

    public void addLoadingInstructionRow() {
        loadingInstructionsRows.add(new LoadingInstructionRow());
    }

    public void removeLoadingInstructionRow(LoadingInstructionRow row) {
        loadingInstructionsRows.remove(row);
    }

    public void addLoadingInstruction(LoadingInstructionRow row) {
        boolean emptyTanker = tankerload.getTanker() == null;
        boolean emptyPosition = StringUtils.isBlank(tankerload.getLoadingOrderPosition());
        if (emptyPosition || emptyTanker) {
            String errorMessage = messagesBundle.getString("fieldNotFilledIn");
            if (emptyPosition) {
                ToastAssistant.showError(MessageFormat.format(errorMessage,
                        applicationBundle.getString("loadingOrderPosition")));
            }

            if (emptyTanker) {
                ToastAssistant.showError(MessageFormat.format(errorMessage,
                        applicationBundle.getString("loadingInstructionVessel")));
            }

            String request = "document.getElementsByClassName('loadingInstructionTabLink')[0].click();";
            Ajax.oncomplete(request);
            return;
        }

        LocalDate creationDate = LocalDate.now();

        OilTypeDto oilType = tankerload.getTankerloadPositions()
                .stream()
                .filter(p -> p.isAssociatedWithBuyer(row.getBuyer()))
                .map(TankerloadPositionDto::getPlanBatch)
                .map(PlanBatchDto::getOilType)
                .findFirst()
                .orElse(null);

        LoadingInstructionDto loadingInstructionDto = LoadingInstructionDto.builder()
                .creationDate(creationDate)
                .customer(row.buyer)
                .loadType(LoadType.UP_TO_FULL_CARGO)
                .tankerload(tankerload)
                .addressee(findAddressee())
                .executive(findExecutive())
                .freightCondition(availableFreightConditions.getDefaultValue())
                .signingCondition(availableSigningConditions.getDefaultValue())
                .consignee(getConsignee(row))
                .cargoAcceptanceType(availableCargoAcceptanceTypes.getDefaultValue())
                .oilType(oilType)
                .build();
        loadingInstructionDto.setDocuments(buildLoadingInstructionDocuments());

        row.loadingInstruction = loadingInstructionDto;

        loadingInstructionEditor.prepare(row);
    }

    private List<LoadingInstructionDocumentDto> buildLoadingInstructionDocuments() {
        return loadingInstructionDocumentTypes.getAll(true, true)
                .stream()
                .map(d -> LoadingInstructionDocumentDto.builder()
                        .id(UUID.randomUUID())
                        .ordinalNumber(d.getDefaultOrdinalNumber())
                        .loadingInstructionDocumentType(d)
                        .originalsNumber(d.getDefaultOriginalsNumber())
                        .copiesNumber(d.getDefaultCopiesNumber())
                        .build())
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private ResponsiblePersonDto findAddressee() {
        if (addressees.size() == 1) {
            return addressees.get(0);
        }

        return getAddresseeByDefault(addressees);
    }

    private ResponsiblePersonDto findExecutive() {
        return executives.stream()
                .filter(e -> Objects.equals(e.getLogin(), user.getUsername()))
                .findFirst()
                .orElse(null);
    }

    private ResponsiblePersonDto getAddresseeByDefault(List<ResponsiblePersonDto> addressees) {
        return addressees.stream()
                .filter(a -> a.getAuthorities()
                        .stream()
                        .anyMatch(AuthorityDto::getByDefault))
                .findFirst()
                .orElse(null);
    }

    private String getConsignee(LoadingInstructionRow row) {
        if (row.getBuyer() == null) {
            return null;
        }

        String defaultConsigneePrefix = loadingInstructionsBundle.getString("defaultConsigneePrefix");
        String buyerName = row.getBuyer().getEnglishName();

        if (StringUtils.isBlank(buyerName)) {
            buyerName = row.getBuyer().getName();
        }

        return String.format("%s %s", defaultConsigneePrefix, buyerName);
    }

    public void onCargoTypeChange() {
        loadingInstructionEditor.close();
        loadingInstructionsRows.clear();
        changeTankerAccordingToCargoType();
        uploadDocumentManager.clearUploadDocuments();
    }

    private void changeTankerAccordingToCargoType() {
        if (tankerload.getTanker() == null) {
            return;
        }

        if (tankerload.getCargoType() == CargoType.OIL) {
            if (tankerload.getTanker().getType().getCargoType() != tankerload.getCargoType()) {
                tankerload.setTanker(null);
                tankerload.setTankerFlag(null);
            }
        }
    }

    public void onTransferringChange() {
        if (!tankerload.isTransferring()) {
            if (tankerload.getShippingDateSince() != null) {
                tankerload.setPlanBatchSince(YearMonth.from(tankerload.getShippingDateSince()));
            }

            if (tankerload.getShippingDateTill() != null) {
                tankerload.setPlanBatchTill(YearMonth.from(tankerload.getShippingDateTill()));
            }
            updateInstructionDependentFields();
        }
    }

    public void onShippingDateSinceChange() {
        if (!tankerload.isTransferring()) {
            tankerload.setPlanBatchSince(YearMonth.from(tankerload.getShippingDateSince()));
            updateInstructionDependentFields();
        }
    }

    public void onShippingDateTillChange() {
        if (!tankerload.isTransferring()) {
            tankerload.setPlanBatchTill(YearMonth.from(tankerload.getShippingDateTill()));
            updateInstructionDependentFields();
        }
    }

    public void updateInstructionDependentFields() {
        if (tankerload.getCargoType() == CargoType.OIL
                && loadingInstructionEditor.isOpened()) {

            loadingInstructionEditor.fillAllAvailablePlanBatches();
        }
    }

    public void createEmptyRelatedShipment() {
        val manualAct = generateManualTransshipmentAct();

        RelatedShipment relatedShipment = RelatedShipment.builder()
                .tankerloadPosition(generateTankerloadPosition())
                .masterTransshipmentAct(manualAct)
                .transshipmentActs(List.of(manualAct))
                .build();
        relatedShipments.add(relatedShipment);
    }

    private TankerloadPositionDto generateTankerloadPosition() {
        MaterialTechnicalResourceNodeDto material = tankerload.getCargoType() == CargoType.OIL
                ? mtrNodeService.getByCode(KsssCodeConstants.MaterialTechnicalResources.OIL)
                : null;

        return TankerloadPositionDto.builder()
                .id(UUID.randomUUID())
                .tankerload(tankerload)
                .netVolume(plannedNetLoadingVolumeTon)
                .material(material)
                .copyOrNew(true)
                .build();
    }

    private TransshipmentActDto generateManualTransshipmentAct() {
        TransshipmentActTypeDto actType = transshipmentActTypes.getValues()
                .stream()
                .filter(type -> type.isBillOfLading(true))
                .reduce((first, second) -> {
                    throw new IllegalStateException("Several suitable act types was found");
                })
                .orElseThrow(() -> new NoSuchElementException("Outside bill of lading act type not found"));

        return TransshipmentActDto.builder()
                .operation(Operation.DISPATCH)
                .actType(actType)
                .cargoType(tankerload.getCargoType())
                .shipmentCondition(shipmentConditions.getByCode(KsssCodeConstants.ShipmentCondition.SEA))
                .transshipmentPoint(tankerload.getDeparturePoint())
                .tanker(tankerload.getTanker())
                .build();
    }

    public void removeRelatedShipment(@NonNull RelatedShipment relatedShipment) {
        if (relatedShipment.getTankerloadPosition().isCopyOrNew()) {
            relatedShipments.remove(relatedShipment);
        } else {
            relatedShipment.removeRelatedShipment();
        }
    }

    public CargoType getTankerTypeCargoTypeFilter() {
        return tankerload.getCargoType() == CargoType.OIL
                ? CargoType.OIL
                : null;
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class ActualLoadingInfo extends SummaryInfo<RelatedShipment> {
        BigDecimal shippedGross = BigDecimal.ZERO;
        BigDecimal shippedNet = BigDecimal.ZERO;
        BigDecimal shippedBarrels = BigDecimal.ZERO;
        BigDecimal netShippedVolume = BigDecimal.ZERO;

        protected ActualLoadingInfo() {
            super();
        }

        @Override
        protected void resetValues() {
            shippedGross = BigDecimal.ZERO;
            shippedNet = BigDecimal.ZERO;
            shippedBarrels = BigDecimal.ZERO;
            netShippedVolume = BigDecimal.ZERO;
        }

        @Override
        protected void addItem(RelatedShipment item) {
            shippedGross = sum(item, shippedGross, RelatedShipment::getShippedGross);
            shippedNet = sum(item, shippedNet, RelatedShipment::getShippedNet);
            shippedBarrels = sum(item, shippedBarrels, RelatedShipment::getShippedBarrels);
            netShippedVolume = sum(item, netShippedVolume,
                    rs -> extractField(rs.getTankerloadPosition(), TankerloadPositionDto::getNetVolume));
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class RelatedShipment implements Serializable {
        TankerloadPositionDto tankerloadPosition;
        TransshipmentActDto masterTransshipmentAct;
        CargoType cargoType;
        List<TransshipmentActDto> transshipmentActs;

        BigDecimal shippedNet;
        BigDecimal shippedGross;
        BigDecimal shippedBarrels;

        public RelatedShipment(TankerloadPositionDto tankerloadPosition,
                               List<TransshipmentActDto> transshipmentActs,
                               CargoType cargoType) {
            this.tankerloadPosition = tankerloadPosition;
            this.transshipmentActs = transshipmentActs;
            this.cargoType = cargoType;

            setMasterTransshipmentAct();

            fillVolumes();
        }

        private void setMasterTransshipmentAct() {
            // В случае, если к позиции номинации привязано несколько актов,
            // то берем первый из отсортированного по датам и номерам списка
            masterTransshipmentAct = transshipmentActs.get(0);
        }

        private void fillVolumes() {
            shippedNet = getActivePositions()
                    .map(p -> p.getAmount().getValue())
                    .reduce(BigDecimal::add)
                    .orElse(null);

            shippedGross = findShippedValue(KsssCodeConstants.Uom.TON_GROSS);

            shippedBarrels = findShippedValue(KsssCodeConstants.Uom.BARREL);
        }

        private BigDecimal findShippedValue(String uomCode) {
            return getActivePositions()
                    .flatMap(position -> position.getAdditionalAmounts().stream())
                    .filter(amount -> Objects.equals(uomCode, amount.getUom().getCode()))
                    .map(AmountDto::getValue)
                    .reduce(BigDecimal::add)
                    .orElse(null);
        }

        public String getPlanBatchFormattedValue() {
            if (tankerloadPosition.getPlanBatch() == null) {
                return null;
            }
            return tankerloadPosition.getPlanBatch().getId() + ", "
                    + tankerloadPosition.getPlanBatch().getShippingPeriod();
        }

        public String getRouteTelegramNumber() {
            PlanBatchDto planBatch = tankerloadPosition.getPlanBatch();
            if (planBatch != null) {
                return extractField(planBatch.getShippingDocument(), ShippingDocumentDto::getRouteTelegramNumber);
            }

            if (cargoType == CargoType.OIL_PRODUCT
                    && masterTransshipmentAct != null
                    && !masterTransshipmentAct.getPositions().isEmpty()) {

                ShipmentDto shipment = masterTransshipmentAct.getPositions().get(0).getShipment();
                return extractField(shipment, ShipmentDto::getWaybillNumber);
            }
            return null;
        }

        public String getProducer(Locale locale) {
            if (tankerloadPosition.getPlanBatch() == null) {
                return null;
            }

            return extractField(tankerloadPosition.getPlanBatch().getProducer(), c -> c.getLocalizedName(locale));
        }

        /**
         * Метод служит для обозначения ручных строк, т.е. позиций номинации с пустым полем Плановая партия,
         * созданных через добавление строк в таблицу "Связанные отгрузки",
         * а не с помощью редактора Плановой Партии или Погрузочной инструкции.
         */
        public boolean isManualRow() {
            return this.tankerloadPosition.getPlanBatch() == null;
        }

        public boolean hasLinkedTransshipmentAct() {
            return transshipmentActs.stream()
                    .map(TransshipmentActDto::getPositions)
                    .flatMap(List::stream)
                    .anyMatch(position -> !position.isDeleted());
        }

        public boolean isOnlyOneOutsideAct() {
            return transshipmentActs.size() == 1
                    && masterTransshipmentAct != null
                    && masterTransshipmentAct.getActType().isOutside();
        }

        private Stream<TransshipmentActPositionDto> getActivePositions() {
            return transshipmentActs.stream()
                    .flatMap(trAct -> trAct.getPositions().stream())
                    .filter(p -> !p.isDeleted()
                            && Objects.equals(p.getTankerloadPosition(), tankerloadPosition));
        }

        private void removeRelatedShipment() {
            tankerloadPosition.setDeleted(true);
            tankerloadPosition.setBalance(false);
            masterTransshipmentAct.setNumber(null);
            masterTransshipmentAct.setDate(null);
            shippedGross = null;
            shippedNet = null;
            shippedBarrels = null;
        }

        public boolean canDelete() {
            return !tankerloadPosition.isDeleted()
                    && isManualRow()
                    && !hasLinkedTransshipmentAct();
        }

        public void onBillOfLadingDateChange() {
            masterTransshipmentAct.setDeliveryDate(masterTransshipmentAct.getDate());
        }
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class LoadingInstructionRow implements Serializable {
        CounterpartyDto buyer;
        LoadingInstructionDto loadingInstruction;

        public String getUnloadingPoints() {
            return loadingInstruction == null
                    ? null
                    : loadingInstruction.getUnloadPoints()
                        .stream()
                        .map(LoadingInstructionUnloadPointDto::getUnloadPoint)
                        .distinct()
                        .map(UnloadPointDto::getDestination)
                        .collect(Collectors.joining(", "));
        }

        public BigDecimal getVolume() {
            if (loadingInstruction != null) {
                return loadingInstruction.getTankerload().getTankerloadPositions()
                        .stream()
                        .filter(p -> !p.isDeleted())
                        .filter(p -> p.getPlanBatch() != null)
                        .filter(p -> p.getPlanBatch().isCommissionOilPlanBatch())
                        .filter(p -> p.getPlanBatch().getReadinessStatus() == ReadinessStatus.COMPLETE)
                        .filter(p -> p.getPlanBatch().getCustomer().equals(buyer))
                        .map(TankerloadPositionDto::getNetVolume)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
            }
            return BigDecimal.ZERO;
        }
    }
}
