package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.customcargodeclarations.LinkedCustomCargoDeclarationQuery;
import com.icicall.lukoil.superproject.application.inspectorpermissions.InspectorPermissionsService;
import com.icicall.lukoil.superproject.application.inventories.AvailableSurplusVolumeFindQuery;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestHistoryQuery;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.requests.IntegrationResponseProcessableCheckQuery;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPositionHasLinkedActPositionsQuery;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPositions;
import com.icicall.lukoil.superproject.application.volumeweightrecalculationparams.VolumeWeightRecalculationParamMapper;
import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.PreviousStageTransshipmentActData;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.utils.PlanBatchTypeUtils;
import com.icicall.lukoil.superproject.common.utils.RequestStatus;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.LinkedCustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.OilQualityIndicator;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.VolumeWeightRecalculationParamDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActChooserDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActPositionDataDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActPositionSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.EntityCodeType;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestResponse;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPositionShipmentStatus;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPositionCode;
import com.icicall.lukoil.superproject.domain.main.utils.TransportEventDatesInfoContent;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.util.stream.Collectors.toList;

@Slf4j
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActService {
    TransshipmentActs transshipmentActs;
    TankerloadPositions tankerloadPositions;
    InspectorPermissionsService inspectorPermissionsService;
    RequestedEntitiesFindQuery<TransshipmentActPosition> requestedPositionsFindQuery;
    RequestedEntitiesFindQuery<TransshipmentAct> requestedActsFindQuery;
    IntegrationResponseProcessableCheckQuery<TransshipmentAct> integrationResponseProcessableCheckQuery;
    IntegrationRequestHistoryQuery<TransshipmentAct> integrationRequestHistoryQuery;
    PreviousStageTransshipmentActFindQuery previousStageDispatchTransshipmentActFindQuery;
    VolumeWeightRecalcParamFindByAdditionalDocumentQuery volumeWeightRecalcParamFindByAdditionalDocumentQuery;
    AlreadyReceivedTransshipmentActsFindQuery alreadyReceivedTransshipmentActsFindQuery;
    TransshipmentActsHasLinkedDocumentsQuery transshipmentActsHasLinkedDocumentsQuery;
    AvailableSurplusVolumeFindQuery availableSurplusVolumeFindQuery;
    TransshipmentActChooserSearchQuery transshipmentActChooserSearchQuery;
    TransshipmentActPositionsDataQuery transshipmentActPositionsDataQuery;
    TankerloadPositionHasLinkedActPositionsQuery tankerloadPositionHasLinkedActPositionsQuery;
    TransshipmentActMapper mapper;
    IntegrationRequestService integrationRequestService;
    ShipmentService shipmentService;
    TransshipmentActAdditionalDocumentsChangesTracker transshipmentActAdditionalDocumentsChangesTracker;
    TransshipmentActDataProvider actDataProvider;
    LinkedCustomCargoDeclarationQuery linkedCustomCargoDeclarationQuery;

    TransshipmentActPositionMapper positionMapper;
    TransshipmentActPositionShortageAllocationMapper positionShortageAllocationMapper;
    VolumeWeightRecalculationParamMapper volumeWeightRecalculationParamMapper;

    public List<TransshipmentActDto> getActs(@NotNull TransshipmentActSearchCriteria searchCriteria) {
        return transshipmentActs.getActs(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public List<DocumentInfo> getDocumentInfo(@NotNull TransshipmentActSearchCriteria searchCriteria) {
        return transshipmentActs.getDocumentInfo(searchCriteria);
    }

    public List<TransshipmentActChooserDto> getChooserActs(@NotNull TransshipmentActSearchCriteria searchCriteria) {
        return transshipmentActChooserSearchQuery.perform(searchCriteria);
    }

    public TransshipmentActDto get(UUID id) {
        return mapper.mapToDto(transshipmentActs.get(id));
    }

    //TODO: refactor saving + validation???
    @Transactional
    public void saveActsChain(@NonNull Collection<TransshipmentActDto> receipts,
                              @NonNull Collection<TransshipmentActDto> dispatches) {
        receipts.forEach(a -> save(mapper.mapToEntity(a), Collections.emptySet()));
        dispatches.forEach(a -> save(mapper.mapToEntity(a), Collections.emptySet()));
    }

    @Transactional
    public TransshipmentAct save(TransshipmentAct transshipmentAct) {
        return save(transshipmentAct, Collections.emptySet());
    }

    /**
     * Метод сохраняет переданный акт и обновляет статусы связанных с ним позиций номинации.
     * @param  transshipmentAct Акт, который необходимо сохранить
     * @param  tankerloadPositionsBeforeSave Список позиций номинации до сохранения (возможно удаленные)
     * @return Сохраненный акт
     */
    private TransshipmentAct save(TransshipmentAct transshipmentAct,
                                  Set<TankerloadPosition> tankerloadPositionsBeforeSave) {
        // Обновляем статусы связанных позиций номинации,
        // если сохраняем документ с типом Коносамент и грузом Нефть
        if (transshipmentAct.getCargoType()
                    == com.icicall.lukoil.superproject.domain.main.enums.CargoType.OIL
                && isBillOfLadingDocumentType(transshipmentAct)) {

            // Сохраняем акт
            TransshipmentAct savedEntity = transshipmentActs.add(transshipmentAct);

            // Получаем список позиций номинации помеченных на удаление
            var deleted = savedEntity.getPositions()
                    .stream()
                    .filter(TransshipmentActPosition::isDeleted)
                    .map(TransshipmentActPosition::getTankerloadPosition)
                    .collect(Collectors.toList());

            var actId = savedEntity.getId();

            // Получаем список позиций номинации которые мы сохранили только что
            var tankerloadPositionsAfterSave = tankerloadPositions.getPositionsByTransshipmentAct(actId);

            var requiredForProcessing = new HashSet<>(tankerloadPositionsAfterSave);
            requiredForProcessing.addAll(tankerloadPositionsBeforeSave);

            requiredForProcessing.stream()
                    .peek(p -> {
                        // Если позиция номинации присутствует в списке после или ссылается на другой акт,
                        // ставим ей статус "Отгружен"
                        // Иначе: позиция номинации больше не ссылается ни на один акт,
                        // ставим ей статус "Не определен"
                        if (tankerloadPositionsAfterSave.contains(p)
                                || tankerloadPositionHasLinkedActPositionsQuery.perform(p.getId(), actId)) {

                            p.setTankerloadPositionShipmentStatus(TankerloadPositionShipmentStatus.LOADED);
                        } else {
                            p.setTankerloadPositionShipmentStatus(TankerloadPositionShipmentStatus.UNSPECIFIED);
                        }

                        // Если позиция номинации помечена на удаление и не ссылается ни на один акт,
                        // ставим ей статус "Не определен"
                        if (deleted.contains(p)
                                && !tankerloadPositionHasLinkedActPositionsQuery.perform(p.getId(), actId)) {

                            p.setTankerloadPositionShipmentStatus(TankerloadPositionShipmentStatus.UNSPECIFIED);
                        }
                    })
                    .forEach(tankerloadPositions::add);

            return savedEntity;
        }

        return transshipmentActs.add(transshipmentAct);
    }

    @Transactional
    public TransshipmentActPositionCode save(TransshipmentActPositionCode transshipmentActPositionCode) {
        return transshipmentActs.add(transshipmentActPositionCode);
    }

    @Transactional
    public RequestResult<TransshipmentActDto> save(TransshipmentActDto transshipmentActDto, String userCompanyId) {
        return save(transshipmentActDto, ExecutionContext.of(userCompanyId));
    }

    RequestResult<TransshipmentActDto> save(TransshipmentActDto transshipmentActDto,
                                            ExecutionContext executionContext) {
        val userCompanyId = executionContext.getUserCompanyId();

        String validationMessage = validate(transshipmentActDto, userCompanyId);

        if (!StringUtils.isBlank(validationMessage)) {
            return RequestResult.buildFailureRequestResult(transshipmentActDto, validationMessage);
        }

        TransshipmentActDto stored = get(transshipmentActDto.getId());
        boolean needToUpAdditionalDocumentsVersion = transshipmentActAdditionalDocumentsChangesTracker.isModified(
                transshipmentActAdditionalDocumentsChangesTracker.get(transshipmentActDto),
                transshipmentActAdditionalDocumentsChangesTracker.get(stored));

        if (needToUpAdditionalDocumentsVersion) {
            transshipmentActDto.setAdditionalDocumentsVersion(Instant.now());
        }

        boolean storedActIsDeleted = extractField(stored, p -> p.getPositions()
                .stream()
                .allMatch(TransshipmentActPositionDto::isDeleted), false);

        if (isActDeleted(transshipmentActDto) && !storedActIsDeleted
                && hasEverBeenIntegrated(transshipmentActDto.getId())) {

            transshipmentActDto.setApprovalStatus(ApprovalStatus.APPROVED);
        }

        ApprovalStatus currentApprovalStatus = extractField(stored, TransshipmentActDto::getApprovalStatus);
        ApprovalStatus changedApprovalStatus = transshipmentActDto.getApprovalStatus();
        boolean statusChanged = currentApprovalStatus != changedApprovalStatus;

        if (statusChanged) {
            Instant currentTimestamp = Instant.now();
            transshipmentActDto.setApprovalStatusTimestamp(currentTimestamp);
            transshipmentActDto.setAdditionalDocumentsVersion(currentTimestamp);
        }

        boolean statusChangedToApproval = statusChanged && changedApprovalStatus == ApprovalStatus.APPROVED;
        boolean everBeenApproved = hasEverBeenApproved(transshipmentActDto.getId());

        transshipmentActDto.setOperation(actDataProvider.getTransshipmentActOperation(transshipmentActDto));

        if (statusChangedToApproval) {
            if (transshipmentActDto.getCargoType() == CargoType.OIL
                    && isNeedToCreatePipeAcceptanceAct(transshipmentActDto)) {

                TransshipmentActDto pipeAcceptanceAct = actDataProvider.createPipeAcceptanceAct(transshipmentActDto);
                TransshipmentActDto savedPipeAcceptanceAct =
                        mapper.mapToDto(transshipmentActs.add(mapper.mapToEntity(pipeAcceptanceAct)));

                exportTransshipmentAct(savedPipeAcceptanceAct, executionContext.getExportDelay());

                getActUndeletedPositions(transshipmentActDto)
                        .forEach(p -> p.setPreviousTransshipmentAct(pipeAcceptanceAct));
            }

            if (!everBeenApproved && matchesCertificateOfOriginTypeCondition(transshipmentActDto)) {
                actDataProvider.addCertificateOfOriginAdditionalDocument(transshipmentActDto);
            }
        }

        // Если тип документа Коносамент по Нефти - получаем связанные с ним
        // позиции номинации, хранящиеся в БД в данный момент
        Set<TankerloadPosition> tankerloadPositionsBeforeSave = transshipmentActDto.getCargoType() == CargoType.OIL
                && isBillOfLadingDocumentType(transshipmentActDto)
                    ? tankerloadPositions.getPositionsByTransshipmentAct(transshipmentActDto.getId())
                    : Collections.emptySet();

        TransshipmentActDto saved =
                mapper.mapToDto(save(mapper.mapToEntity(transshipmentActDto), tankerloadPositionsBeforeSave));

        if (statusChangedToApproval) {
            exportTransshipmentAct(saved, executionContext.getExportDelay());

            if (!CollectionUtils.isEmpty(saved.getAdditionalDocuments())) {
                exportTransshipmentActAdditionalInfo(saved, executionContext.getExportDelay());
            }

            if ((transshipmentActDto.getShipmentCondition().isRailway()
                    || transshipmentActDto.getShipmentCondition().isSea()
                    || transshipmentActDto.getShipmentCondition().isPipe())
                    && transshipmentActDto.getOperation() == Operation.RECEIPT
                    && !isActDeleted(transshipmentActDto)
                    && isAllPositionsMatchPredicate(transshipmentActDto,
                                                    TransshipmentActPositionDto::getPlanBatch,
                                                    this::isCommissionOilWithoutTransportation)) {

                if (!everBeenApproved) {
                    TransshipmentActDto acceptanceToCommissionDocument =
                            actDataProvider.createAcceptanceToCommissionDocument(transshipmentActDto);

                    TransshipmentActDto savedAcceptanceDocument = mapper.mapToDto(transshipmentActs.add(
                            mapper.mapToEntity(acceptanceToCommissionDocument)));

                    exportTransshipmentAct(savedAcceptanceDocument, executionContext.getExportDelay());
                } else {
                    return RequestResult.buildSuccessRequestResult(saved, "checkRelatedAcceptanceDocument");
                }
            }
        }
        return RequestResult.buildSuccessRequestResult(saved);
    }

    public boolean matchesCertificateOfOriginTypeCondition(TransshipmentActDto act) {
        return act != null
                && act.getCargoType() != CargoType.GAS_CONDENSATE
                && act.getActType().isBillOfLading();
    }

    private String validate(TransshipmentActDto transshipmentAct, String userCompanyId) {
        if (!inspectorPermissionsService.isActMatchForPermissions(transshipmentAct, userCompanyId)) {
            return "thereAreNoSuitablePermissionsToCreateThisAct";
        }

        if (transshipmentAct.getCargoType() == CargoType.OIL
                && !actHasDensity20(transshipmentAct)
                && !isActDeleted(transshipmentAct)
                && !isPositionBarrelEqualsActBarrel(transshipmentAct)) {
            return "actsVolumeBarrelIsNotEqualToPositionsVolumeBarrelSum";
        }

        if (transshipmentAct.getActType().getActionType() != ActionType.RECEIPT) {
            return null;
        }

        if (!transshipmentAct.getShipmentCondition().isPipe() && !transshipmentAct.getActType().isOutside()) {
            if (isAllPositionsMustFillPreviousAct(transshipmentAct)
                    && isThereAnyPositionWithEmptyPreviousAct(transshipmentAct)) {
                return "allPositionsDocumentMustHaveFilledPreviousTransshipmentAct";
            }

            if (isPresentPreviousActInAnyTransshipmentActWithReceiptType(transshipmentAct)) {
                return "transshipmentActWasAlreadyReceived";
            }
        }

        if (transshipmentAct.getShipmentCondition().isPipe()
                && isOppositeTypeActPresent(transshipmentAct)
                && isThereAnyPositionWithEmptyPreviousAct(transshipmentAct)) {
            return "allPositionsDocumentMustHaveFilledPreviousTransshipmentAct";
        }

        return null;
    }

    private boolean actHasDensity20(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getVolumeWeightRecalculationParams()
                .stream()
                .anyMatch(vol -> vol.getQualityIndicator() == OilQualityIndicator.DENSITY_20);
    }

    /**
     * Данная проверка действительна только для не удаленных актов.
     */
    private boolean isPositionBarrelEqualsActBarrel(TransshipmentActDto transshipmentAct) {
        BigDecimal actBarrel = transshipmentAct.getAdditionalAmounts()
                .stream()
                .filter(amount -> Objects.equals(KsssCodeConstants.Uom.BARREL, amount.getUom().getCode()))
                .map(AmountDto::getValue)
                .findFirst()
                .orElse(BigDecimal.ZERO);

        return transshipmentAct.getPositions()
                .stream()
                .filter(pos -> !pos.isDeleted())
                .flatMap(pos -> pos.getAdditionalAmounts().stream())
                .filter(amount -> Objects.equals(KsssCodeConstants.Uom.BARREL, amount.getUom().getCode()))
                .map(AmountDto::getValue)
                .reduce(actBarrel, BigDecimal::subtract)
                .signum() == 0;
    }

    private boolean isOppositeTypeActPresent(TransshipmentActDto transshipmentAct) {
        var shipmentIds = getActUndeletedPositions(transshipmentAct)
                .map(TransshipmentActPositionDto::getShipment)
                .filter(Objects::nonNull)
                .map(ShipmentDto::getId)
                .collect(Collectors.toSet());

        if (CollectionUtils.isEmpty(shipmentIds)) {
            return false;
        }

        return shipmentService.oppositeActPositionsExist(shipmentIds, false);
    }

    /**
     * Метод определяет, должны ли все позиции Первичного документа иметь заполненное поле
     * предыдущего плеча в {@link TransshipmentActPositionDto}.
     *
     * @return true - если был найден существующий Первичный документ с типом Акт-приема
     *         у которого позиция хранит отгрузку из коллекции {@code shipmentIds}
     *         и где поле {@code previousTransshipmentAct} == null в найденном документе <br>
     *         иначе false
     */
    private boolean isAllPositionsMustFillPreviousAct(TransshipmentActDto transshipmentAct) {
        var shipmentIds = getActUndeletedPositions(transshipmentAct)
                .map(TransshipmentActPositionDto::getShipment)
                .filter(Objects::nonNull)
                .map(ShipmentDto::getId)
                .collect(Collectors.toSet());

        if (CollectionUtils.isEmpty(shipmentIds)) {
            return false;
        }

        var searchCriteria = TransshipmentActSearchCriteria.builder()
                .transshipmentFromShipment(true)
                .actionType(ActionType.RECEIPT)
                .cargoType(CargoType.OIL_PRODUCT)
                .shipmentIds(shipmentIds)
                .onlyActive(true)
                .excludedTransshipmentActId(transshipmentAct.getId())
                .build();

        var receiptActs = getActs(searchCriteria);

        if (CollectionUtils.isEmpty(receiptActs)) {
            return false;
        }

        return receiptActs.stream()
                .anyMatch(ra -> isAllPositionsMatchPredicate(ra,
                        Function.identity(),
                        this::isEmptyPreviousTransshipmentAct));
    }

    private boolean isEmptyPreviousTransshipmentAct(TransshipmentActPositionDto position) {
        return position.getPreviousTransshipmentAct() == null;
    }

    private boolean isThereAnyPositionWithEmptyPreviousAct(TransshipmentActDto transshipmentAct) {
        return getActUndeletedPositions(transshipmentAct)
                .anyMatch(this::isEmptyPreviousTransshipmentAct);
    }

    /**
     * Метод пытается найти акты приема у которых позиции имеют хотя бы одно указанное предыдущее плечо из списка
     * предыдущих плеч {@code prevActIds} с типом DISPATCH у сохраняемого акта приема.
     * @param transshipmentAct Сохраняемый Акт приема
     * @return true - если был найден хотя бы один акт
     *         в котором указано предыдущее плечо из списка {@code prevActIds},
     *         иначе false
     */
    private boolean isPresentPreviousActInAnyTransshipmentActWithReceiptType(TransshipmentActDto transshipmentAct) {
        var prevActIds = getActUndeletedPositions(transshipmentAct)
                .map(TransshipmentActPositionDto::getPreviousTransshipmentAct)
                .filter(Objects::nonNull)
                .map(TransshipmentActDto::getId)
                .collect(Collectors.toSet());

        var searchCriteria = TransshipmentActSearchCriteria.builder()
                .actionType(ActionType.RECEIPT)
                .excludedTransshipmentActId(transshipmentAct.getId())
                .previousActIds(prevActIds)
                .build();

        return alreadyReceivedTransshipmentActsFindQuery.perform(searchCriteria);
    }

    private boolean isNeedToCreatePipeAcceptanceAct(TransshipmentActDto transshipmentAct) {
        return isBillOfLadingDocumentType(transshipmentAct)
                && !isActDeleted(transshipmentAct)
                && isAllPositionsMatchPredicate(transshipmentAct,
                                                TransshipmentActPositionDto::getPlanBatch,
                                                PlanBatchTypeUtils::isCommissionOilWithTransportationBySea)
                && isAllPositionsMatchPredicate(transshipmentAct,
                                                Function.identity(),
                                                this::isEmptyPreviousTransshipmentAct);
    }

    private <T> boolean isAllPositionsMatchPredicate(TransshipmentActDto transshipmentAct,
                                                     Function<TransshipmentActPositionDto, T> mapper,
                                                     Predicate<T> predicate) {
        return getActUndeletedPositions(transshipmentAct)
                .map(mapper)
                .allMatch(predicate);
    }

    private boolean isCommissionOilWithoutTransportation(PlanBatchDto planBatch) {
        return planBatch != null
                && planBatch.getPlanBatchType() == COMMISSION_OIL_WITHOUT_TRANSPORTATION;
    }

    private boolean isBillOfLadingDocumentType(TransshipmentActDto transshipmentAct) {
        return transshipmentAct != null
                && transshipmentAct.getActType().getActionType() == ActionType.DISPATCH
                && !transshipmentAct.getActType().isOutside()
                && transshipmentAct.getShipmentCondition().isSea();
    }

    private boolean isBillOfLadingDocumentType(TransshipmentAct transshipmentAct) {
        return transshipmentAct != null
                && transshipmentAct.getActType().getActionType()
                    == com.icicall.lukoil.superproject.domain.main.transshipmentacts.ActionType.DISPATCH
                && !transshipmentAct.getActType().isOutside()
                && transshipmentAct.getShipmentCondition().getCode().equals(SEA);
    }

    private Stream<TransshipmentActPositionDto> getActUndeletedPositions(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getPositions()
                .stream()
                .filter(p -> !p.isDeleted());
    }

    private boolean hasEverBeenApproved(UUID id) {
        return transshipmentActs.hasEverBeenApproved(id);
    }

    public boolean hasEverBeenIntegrated(@NonNull UUID id) {
        return transshipmentActs.hasEverBeenIntegrated(id);
    }

    public Collection<TransshipmentActPosition> getRequestedEntities(@NonNull UUID integrationRequestId) {
        return requestedPositionsFindQuery.perform(integrationRequestId);
    }

    public Optional<TransshipmentAct> findRequestedEntity(@NonNull UUID integrationRequestId) {
        return requestedActsFindQuery.perform(integrationRequestId)
                .stream()
                .findFirst();
    }

    public Collection<TransshipmentAct> getTransshipmentActRequestedEntities(@NonNull UUID integrationRequestId) {
        return requestedActsFindQuery.perform(integrationRequestId);
    }

    public Collection<TransportEventDatesInfoContent> getTransportEventDatesInfoDatesRequestedEntities(
            @NonNull UUID integrationRequestId) {

        return new ArrayList<>(requestedActsFindQuery.perform(integrationRequestId));
    }

    public Collection<TransshipmentActPosition> getActPositions(@NonNull Collection<String> codes,
                                                                @NonNull EntityCodeType entityCodeType) {
        return transshipmentActs.getActPositions(codes, entityCodeType);
    }

    public Collection<TransshipmentActPositionDto> getPositionsForShortages(@NonNull Collection<UUID> positionIds) {
        return transshipmentActs.getActPositions(positionIds)
                .stream()
                .map(positionShortageAllocationMapper::mapToDto)
                .collect(Collectors.toList());
    }

    public Optional<PreviousStageTransshipmentActData> findPreviousStageActData(
            @NonNull UUID transshipmentActPositionId) {
        return previousStageDispatchTransshipmentActFindQuery.perform(transshipmentActPositionId);
    }

    public List<TransshipmentActDto> getActsByTankerloadPositionId(@NonNull UUID tankerloadPositionId) {
        return transshipmentActs.getActsByTankerloadPositionId(tankerloadPositionId)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    @Transactional
    public void updateExternalCode(String positionId, String externalCode) {
        transshipmentActs.handleTransshipmentActPositionCode(positionId, externalCode);
    }

    @Transactional
    public void exportTransshipmentActAdditionalInfo(@NonNull UUID transshipmentActId) {
        TransshipmentActDto transshipmentAct = get(transshipmentActId);
        exportTransshipmentActAdditionalInfo(transshipmentAct, Duration.ZERO);
    }

    private void exportTransshipmentActAdditionalInfo(@NotNull TransshipmentActDto transshipmentAct,
                                                      @NotNull Duration delay) {
        integrationRequestService.post(DataFlow.ACT_ADDITIONAL_DOCUMENTS,
                new ExportEntity() {
                    @Override
                    public String getEntityId() {
                        return transshipmentAct.getId().toString();
                    }

                    @Override
                    public Instant getEntityIntegrationVersion() {
                        return transshipmentAct.getAdditionalDocumentsVersion();
                    }
                },
                TransshipmentActIntegrationRequestStatus::new,
                delay);
    }

    private void exportTransshipmentAct(@NotNull TransshipmentActDto transshipmentAct, @NonNull Duration delay) {
        integrationRequestService.post(
                DataFlow.ACTS, transshipmentAct, TransshipmentActIntegrationRequestStatus::new, delay);
    }

    @Transactional
    public void requestExternalLinkedDocuments(@NotNull Collection<UUID> transshipmentActs) {
        try {
            val entities = transshipmentActs.stream()
                    .map(entityId ->
                            new ExportEntity() {
                                @Override
                                public String getEntityId() {
                                    return String.valueOf(entityId);
                                }

                                @Override
                                public Instant getEntityIntegrationVersion() {
                                    return null;
                                }
                            }
                    ).collect(Collectors.toList());
            integrationRequestService.post(DataFlow.ACT_EXTERNAL_LINKED_DOCUMENTS_REQUEST,
                    entities,
                    TransshipmentActIntegrationRequestStatus::new);
        } catch (Exception e) {
            log.error("Failed to post integration request of transshipmentActs with ids = " + transshipmentActs, e);
        }
    }

    public boolean isIntegrationRequestResponseProcessable(IntegrationRequest integrationRequest,
                                                           IntegrationRequestResponse response) {
        return integrationResponseProcessableCheckQuery.perform(
                integrationRequest, response.getEntityId(), response.getMessageTimestamp());
    }

    public UUID getTransshipmentActIdFor(@NonNull String positionCode) {
        return transshipmentActs.findTransshipmentActIdBy(positionCode, EntityCodeType.OUTBOUND)
                .orElseThrow(() -> new NoSuchElementException("Unknown position code " + positionCode));
    }

    public Collection<RequestHistory> getTransshipmentActRequestHistory(UUID id) {
        Collection<String> positionIds = transshipmentActs.get(id)
                .getPositions()
                .stream()
                .map(p -> extractField(p.getCode(EntityCodeType.OUTBOUND), TransshipmentActPositionCode::getValue))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        return integrationRequestHistoryQuery.perform(String.valueOf(id), positionIds, DataFlow.ACTS);
    }

    public Collection<RequestHistory> getAdditionalDocumentsRequestHistory(UUID id) {
        return integrationRequestHistoryQuery.perform(String.valueOf(id), DataFlow.ACT_ADDITIONAL_DOCUMENTS);
    }

    public Collection<RequestHistory> getTransportEventDatesRequestHistory(UUID id) {
        return integrationRequestHistoryQuery.perform(String.valueOf(id), DataFlow.ACT_TRANSPORT_EVENT_DATES);
    }

    /**
     * Данный метод используется для поиска позиций документов отгрузки по id актов приема, которые являются предыдущим
     * плечом в позициях. Далее данная информация используется для расчета объемов позиций создаваемых документов
     * отгрузки на основе позиций актов приема и найденных позиций.
     *
     * @param actsIds      идентификаторы актов, являющиеся предыдущим плечом
     * @return список позиций "следующих" плеч
     */
    public List<TransshipmentActPositionDto> getNextActsPositions(Set<UUID> actsIds) {
        return transshipmentActs.getNextActsPositions(actsIds)
                .stream()
                .map(positionMapper::mapToDto)
                .collect(Collectors.toList());
    }

    public List<VolumeWeightRecalculationParamDto> findVolumeWeightRecalcParamsByAdditionalDocument(
            UUID excludedActId,
            AdditionalDocumentDto additionalDocument) {
        if (additionalDocument == null) {
            return Collections.emptyList();
        }

        return volumeWeightRecalcParamFindByAdditionalDocumentQuery.perform(
                        excludedActId,
                        additionalDocument.getType().name(),
                        additionalDocument.getNumber(),
                        additionalDocument.getDate())
                .stream()
                .map(volumeWeightRecalculationParamMapper::mapToDto)
                .collect(toList());
    }

    /**
     * Метод удаляет выбранные документы.
     * Удаляемые документы должны соответствовать следующим условиям:
     * <br>
     * - Все выбранные документы со статусом {@link ApprovalStatus#DRAFT};<br>
     * - Все позиции выбранных документов имеют признак
     * {@link TransshipmentActPosition#isDeleted()} равным {@code false};<br>
     * - Все выбранные документы не указаны ни в одной неудаленной позиции в поле Номер документа предыдущего плеча;
     */
    @Transactional
    public RequestStatus markDeleted(@NonNull List<UUID> ids) {
        RequestStatus.RequestStatusBuilder requestStatusBuilder = RequestStatus.builder();

        Set<String> errors = new HashSet<>();

        boolean singleId = ids.size() == 1;

        var acts = transshipmentActs.getActs(TransshipmentActSearchCriteria.builder().ids(ids).build());

        for (TransshipmentAct transshipmentAct : acts) {
            if (transshipmentAct.getApproval().getStatus() != Approval.Status.DRAFT) {
                var errorMsg = singleId
                        ? "needToTransferDocumentToDraftStatus"
                        : "allSelectedDocumentsMustBeDraft";

                errors.add(errorMsg);
            }

            if (isActDeleted(transshipmentAct)) {
                var errorMsg = singleId
                        ? "selectedRecordHasAlreadyBeenDeleted"
                        : "allSelectedDocumentsMustNotBeDeleted";
                errors.add(errorMsg);
            }
        }

        if (hasLinkedDocuments(ids)) {
            var errorMsg = singleId
                    ? "unableToDeleteRecordThereAreRelatedDocuments"
                    : "allSelectedDocumentsMustNotHaveLinkedDocuments";
            errors.add(errorMsg);
        }

        errors.forEach(requestStatusBuilder::withMessage);

        if (!CollectionUtils.isEmpty(errors)) {
            return requestStatusBuilder.failure().build();
        }

        acts.forEach(act -> {
            act.getPositions().forEach(p -> p.setDeleted(true));
            save(act);
        });

        return requestStatusBuilder.success().build();
    }

    @Transactional
    public RequestStatus markDeleted(@NonNull List<UUID> ids, @NonNull String userCompanyId) {
        RequestStatus.RequestStatusBuilder requestStatusBuilder = RequestStatus.builder();

        Set<String> errors = new HashSet<>();

        var acts = transshipmentActs.getActs(TransshipmentActSearchCriteria.builder().ids(ids).build());

        List<TransshipmentAct> unableToDelete = new ArrayList<>();

        for (TransshipmentAct transshipmentAct : acts) {
            if (transshipmentAct.getApproval().getStatus() != Approval.Status.DRAFT) {

                unableToDelete.add(transshipmentAct);
                requestStatusBuilder.withMessage(
                        "unableToDeleteApprovedDocument", List.of(transshipmentAct.getNumber()));
            }

            if (isActDeleted(transshipmentAct)) {

                unableToDelete.add(transshipmentAct);
                requestStatusBuilder.withMessage(
                        "unableToDeleteDeletedDocument", List.of(transshipmentAct.getNumber()));
            }

            if (hasLinkedDocuments(transshipmentAct.getId())) {

                unableToDelete.add(transshipmentAct);
                requestStatusBuilder.withMessage(
                        "unableToDeleteLinkedDocument", List.of(transshipmentAct.getNumber()));
            }
        }

        acts.removeAll(unableToDelete);

        acts.forEach(act -> {
            TransshipmentActDto dto = mapper.mapToDto(act);
            dto.getPositions().forEach(p -> p.setDeleted(true));
            RequestResult<TransshipmentActDto> result = save(dto, userCompanyId);
            if (result.isFailure()) {
                Optional.ofNullable(result.getMessages()).ifPresent(errors::addAll);
            }
        });

        errors.forEach(requestStatusBuilder::withMessage);

        if (!CollectionUtils.isEmpty(errors) || !CollectionUtils.isEmpty(unableToDelete)) {
            return requestStatusBuilder.failure().build();
        }

        return requestStatusBuilder.success().build();
    }

    @Transactional
    public RequestStatus markDeleted(@NonNull UUID id, @NonNull String userCompanyId) {
        return markDeleted(List.of(id), userCompanyId);
    }

    @Transactional
    public RequestStatus exportTransportEventDates(@NotNull Collection<UUID> ids) {
        RequestStatus.RequestStatusBuilder requestStatusBuilder = RequestStatus.builder();
        try {
            Collection<TransshipmentActDto> invalidActs = transshipmentActs.getInvalidTransportEventDates(ids);
            Set<UUID> invalidActIds = invalidActs.stream()
                    .map(TransshipmentActDto::getId)
                    .collect(Collectors.toSet());
            val entities = ids.stream()
                    .filter(id -> !invalidActIds.contains(id))
                    .map(entityId ->
                            new ExportEntity() {
                                @Override
                                public String getEntityId() {
                                    return String.valueOf(entityId);
                                }

                                @Override
                                public Instant getEntityIntegrationVersion() {
                                    return null;
                                }
                            })
                    .toList();
            if (!CollectionUtils.isEmpty(entities)) {
                integrationRequestService.post(DataFlow.ACT_TRANSPORT_EVENT_DATES,
                        entities,
                        TransshipmentActIntegrationRequestStatus::new);
            }
            invalidActs.forEach(act -> requestStatusBuilder.withMessage(
                    "transportEventDatesFieldsAreNotFilledInAct",
                    List.of(act.getNumber(), DateUtils.getDateFormatter().format(act.getDate()))));
        } catch (Exception e) {
            log.error("Failed to post integration request of shipment transport events with ids = " + ids, e);
        }
        return requestStatusBuilder.build();
    }

    /**
     * Метод проверяет, что у Первичного документа удалены все позиции.
     * @param  transshipmentAct Первичный документ.
     * @return true - если акт является удаленным <br>
     *         иначе false
     */
    private boolean isActDeleted(TransshipmentAct transshipmentAct) {
        return transshipmentAct.getPositions()
                .stream()
                .allMatch(TransshipmentActPosition::isDeleted);
    }

    public boolean isActDeleted(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getPositions()
                .stream()
                .allMatch(TransshipmentActPositionDto::isDeleted);
    }

    public boolean hasLinkedDocuments(UUID id) {
        return hasLinkedDocuments(List.of(id));
    }

    private boolean hasLinkedDocuments(List<UUID> ids) {
        return transshipmentActsHasLinkedDocumentsQuery.perform(ids);
    }

    public boolean isExists(TransshipmentActSearchCriteria searchCriteria) {
        return transshipmentActs.isExists(searchCriteria);
    }

    public BigDecimal getAvailableSurplusVolume(@NonNull UUID inventoryPositionId,
                                                @NonNull List<UUID> excludedActPositionIds) {
        return availableSurplusVolumeFindQuery.perform(inventoryPositionId, excludedActPositionIds);
    }

    public Optional<TransshipmentAct> find(TransshipmentActSearchCriteria searchCriteria) {
        return transshipmentActs.find(searchCriteria);
    }

    public Map<PlanBatchDto, List<TransshipmentActPositionDto>> getPositionsGroupedByPlanBatch(
            UUID actTypeId,
            UUID operationPointId,
            List<PlanBatchDto> planBatches,
            List<UUID> positionsIdsToExclude) {

        List<Integer> planBatchesIds = planBatches.stream()
                .map(PlanBatchDto::getId)
                .collect(toList());

        return transshipmentActs.getPositionsBy(actTypeId, operationPointId, planBatchesIds, positionsIdsToExclude)
                .stream()
                .map(positionMapper::mapToDto)
                .collect(Collectors.groupingBy(TransshipmentActPositionDto::getPlanBatch, toList()));
    }

    public Collection<TransshipmentActDto> getTransshipmentActsWithNoShipmentAndSurplus(Collection<UUID> ids) {
        return transshipmentActs.getTransshipmentActsWithNoShipmentAndSurplus(ids);
    }

    public Collection<TransshipmentActDto> getActsWithDeletedShipments(@NonNull Collection<UUID> ids) {
        return transshipmentActs.getActsWithDeletedShipments(ids);
    }

    public List<LinkedCustomCargoDeclarationDto> getLinkedCustomCargoDeclarations(@NonNull UUID documentId) {
        return linkedCustomCargoDeclarationQuery.perform(documentId);
    }

    public List<TransshipmentActPositionDataDto> getPositionsData(
            @NonNull TransshipmentActPositionSearchCriteria searchCriteria) {

        return transshipmentActPositionsDataQuery.perform(searchCriteria);
    }

    public boolean checkIfActFromRemoteTerminal(@NonNull UUID transshipmentActId) {
        return transshipmentActs.checkIfActFromRemoteTerminal(transshipmentActId);
    }
}
