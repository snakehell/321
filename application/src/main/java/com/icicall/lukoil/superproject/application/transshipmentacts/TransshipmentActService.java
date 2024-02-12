package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.inventories.AvailableSurplusVolumeFindQuery;
import com.icicall.lukoil.superproject.application.operations.OperationService;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestHistoryQuery;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.requests.IntegrationResponseProcessableCheckQuery;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypeService;
import com.icicall.lukoil.superproject.application.utils.Constants;
import com.icicall.lukoil.superproject.application.volumeweightrecalculationparams.VolumeWeightRecalculationParamMapper;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.PreviousStageTransshipmentActData;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.VolumeWeightRecalculationParamDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActChooserDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.ActsDistributionInfo;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.EntityCodeType;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestResponse;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.PIPE;
import static com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION;
import static com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActService {
    TransshipmentActs transshipmentActs;
    RequestedEntitiesFindQuery<TransshipmentActPosition> requestedPositionsFindQuery;
    RequestedEntitiesFindQuery<TransshipmentAct> requestedActsFindQuery;
    IntegrationResponseProcessableCheckQuery<TransshipmentAct> integrationResponseProcessableCheckQuery;
    IntegrationRequestHistoryQuery<TransshipmentAct> integrationRequestHistoryQuery;
    PreviousStageTransshipmentActFindQuery previousStageDispatchTransshipmentActFindQuery;
    VolumeWeightRecalcParamFindByAdditionalDocumentQuery volumeWeightRecalcParamFindByAdditionalDocumentQuery;
    AlreadyReceivedTransshipmentActsFindQuery alreadyReceivedTransshipmentActsFindQuery;
    TransshipmentActHasLinkedDocumentsQuery transshipmentActHasLinkedDocumentsQuery;
    AvailableSurplusVolumeFindQuery availableSurplusVolumeFindQuery;
    TransshipmentActChooserSearchQuery transshipmentActChooserSearchQuery;
    ActsDistributionInfoQuery actsDistributionInfoQuery;
    TransshipmentActMapper mapper;
    IntegrationRequestService integrationRequestService;
    OperationService operationService;
    TransshipmentActTypeService transshipmentActTypeService;
    TransportHubService transportHubService;
    ShipmentConditionService shipmentConditionService;
    ShipmentService shipmentService;

    TransshipmentActPositionMapper positionMapper;
    VolumeWeightRecalculationParamMapper volumeWeightRecalculationParamMapper;

    public List<TransshipmentActDto> getActs(@NotNull TransshipmentActSearchCriteria searchCriteria) {
        return transshipmentActs.getActs(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public List<TransshipmentActChooserDto> getChooserActs(@NotNull TransshipmentActSearchCriteria searchCriteria) {
        return transshipmentActChooserSearchQuery.perform(searchCriteria);
    }

    public TransshipmentActDto get(UUID id) {
        return mapper.mapToDto(transshipmentActs.get(id));
    }

    @Transactional
    public TransshipmentAct save(TransshipmentAct transshipmentAct) {
        return transshipmentActs.add(transshipmentAct);
    }

    @Transactional
    public TransshipmentActPosition save(TransshipmentActPosition transshipmentActPosition) {
        return transshipmentActs.add(transshipmentActPosition);
    }

    @Transactional
    public RequestResult<TransshipmentActDto> save(TransshipmentActDto transshipmentActDto) {
        String validationMessage = validate(transshipmentActDto);

        if (!StringUtils.isBlank(validationMessage)) {
            return RequestResult.buildFailureRequestResult(transshipmentActDto, validationMessage);
        }

        Approval currentApproval = getCurrentApprovalStatus(transshipmentActDto);

        if (currentApproval == null
                || currentApproval.getStatus() == null
                || isStatusChanged(currentApproval.getStatus(), transshipmentActDto.getApprovalStatus())) {
            Instant currentTimestamp = Instant.now();
            transshipmentActDto.setApprovalStatusTimestamp(currentTimestamp);
        }

        boolean statusChangedToApproval = isStatusChangedToApproval(transshipmentActDto, currentApproval);
        boolean everBeenApproved = hasEverBeenApproved(transshipmentActDto.getId());

        transshipmentActDto.setOperation(getTransshipmentActOperation(transshipmentActDto));

        if (statusChangedToApproval) {
            if (transshipmentActDto.getCargoType() == CargoType.OIL
                    && isNeedToCreatePipeAcceptanceAct(transshipmentActDto)) {

                TransshipmentActDto pipeAcceptanceAct = createPipeAcceptanceAct(transshipmentActDto);
                TransshipmentActDto savedPipeAcceptanceAct =
                        mapper.mapToDto(transshipmentActs.add(mapper.mapToEntity(pipeAcceptanceAct)));

                exportTransshipmentAct(savedPipeAcceptanceAct);

                getActUndeletedPositions(transshipmentActDto)
                        .forEach(p -> p.setPreviousTransshipmentAct(pipeAcceptanceAct));
            }
        }

        TransshipmentActDto saved = mapper.mapToDto(transshipmentActs.add(mapper.mapToEntity(transshipmentActDto)));

        if (statusChangedToApproval) {
            exportTransshipmentAct(saved);

            if ((transshipmentActDto.getShipmentCondition().isRailway()
                    || transshipmentActDto.getShipmentCondition().isSea()
                    || transshipmentActDto.getShipmentCondition().isPipe())
                    && transshipmentActDto.getOperation() == Operation.RECEIPT
                    && isAllPositionsMatchPredicate(transshipmentActDto,
                                                    TransshipmentActPositionDto::getPlanBatch,
                                                    this::isCommissionOilWithoutTransportation)) {

                if (!everBeenApproved) {
                    TransshipmentActDto acceptanceToCommissionDocument =
                            createAcceptanceToCommissionDocument(transshipmentActDto);

                    TransshipmentActDto savedAcceptanceDocument = mapper.mapToDto(transshipmentActs.add(
                            mapper.mapToEntity(acceptanceToCommissionDocument)));

                    exportTransshipmentAct(savedAcceptanceDocument);
                } else {
                    return RequestResult.buildSuccessRequestResult(saved, "checkRelatedAcceptanceDocument");
                }
            }
        }
        return RequestResult.buildSuccessRequestResult(saved);
    }

    private String validate(TransshipmentActDto transshipmentAct) {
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
        return isBillOfLandingDocumentType(transshipmentAct)
                && isAllPositionsMatchPredicate(transshipmentAct,
                                                TransshipmentActPositionDto::getPlanBatch,
                                                this::isCommissionOilWithTransportationBySea)
                && isAllPositionsMatchPredicate(transshipmentAct,
                                                Function.identity(),
                                                this::isEmptyPreviousTransshipmentAct);
    }

    private boolean isStatusChangedToApproval(TransshipmentActDto transshipmentAct, Approval currentApproval) {
        return transshipmentAct.getApprovalStatus() == ApprovalStatus.APPROVED
                && (currentApproval == null || currentApproval.getStatus() == Approval.Status.DRAFT);
    }

    private <T> boolean isAllPositionsMatchPredicate(TransshipmentActDto transshipmentAct,
                                                     Function<TransshipmentActPositionDto, T> mapper,
                                                     Predicate<T> predicate) {
        return getActUndeletedPositions(transshipmentAct)
                .map(mapper)
                .allMatch(predicate);
    }

    private boolean isCommissionOilWithTransportationBySea(PlanBatchDto planBatch) {
        return planBatch != null
                && planBatch.getPlanBatchType() == COMMISSION_OIL_WITH_TRANSPORTATION
                && planBatch.getBusinessOperation().getShipmentCondition().isSea();
    }

    private boolean isCommissionOilWithoutTransportation(PlanBatchDto planBatch) {
        return planBatch != null
                && planBatch.getPlanBatchType() == COMMISSION_OIL_WITHOUT_TRANSPORTATION;
    }

    private boolean isBillOfLandingDocumentType(TransshipmentActDto transshipmentAct) {
        return transshipmentAct != null
                && transshipmentAct.getActType().getActionType() == ActionType.DISPATCH
                && !transshipmentAct.getActType().isOutside()
                && transshipmentAct.getShipmentCondition().isSea();
    }

    private TransshipmentActDto createPipeAcceptanceAct(TransshipmentActDto transshipmentAct) {
        ShipmentConditionDto shipmentCondition = shipmentConditionService.getByCode(PIPE);

        TransshipmentActTypeSearchCriteria searchCriteria = TransshipmentActTypeSearchCriteria.builder()
                .actionType(ActionType.RECEIPT)
                .shipmentCondition(shipmentCondition)
                .build();
        TransshipmentActTypeDto transshipmentActType = transshipmentActTypeService.getAll(searchCriteria)
                .stream()
                .findAny()
                .orElseThrow(() -> new NoSuchElementException("Transshipment act type not found by action type:"
                        + ActionType.RECEIPT));

        PlanBatchDto planBatch = getActUndeletedPositions(transshipmentAct)
                .findFirst()
                .map(TransshipmentActPositionDto::getPlanBatch)
                .get();

        String documentNumber = extractField(planBatch.getTransportationOrder(),
                TransportationOrderDto::getRouteTelegramNumber);
        if (StringUtils.isBlank(documentNumber)) {
            documentNumber = String.valueOf(planBatch.getId());
        }

        RouteNodeDto transshipmentPoint = transportHubService.findTransshipmentUnitFor(
                transshipmentAct.getTransshipmentPoint(),
                        PIPE,
                        CargoType.OIL)
                .orElse(transshipmentAct.getTransshipmentPoint());

        TransshipmentActDto pipeAcceptanceAct = TransshipmentActDto.builder()
                .actType(transshipmentActType)
                .cargoType(CargoType.OIL)
                .material(transshipmentAct.getMaterial())
                .shipmentCondition(shipmentCondition)
                .number(documentNumber)
                .date(transshipmentAct.getDate())
                .transshipmentPoint(transshipmentPoint)
                .destinationPoint(transshipmentPoint)
                .approvalStatus(ApprovalStatus.APPROVED)
                .approvalStatusTimestamp(Instant.now())
                .amount(transshipmentAct.getAmount())
                .additionalAmounts(transshipmentAct.getAdditionalAmounts())
                .build();

        List<TransshipmentActPositionDto> pipeAcceptanceActPositions =
                createActPositions(pipeAcceptanceAct, transshipmentAct);

        pipeAcceptanceAct.setPositions(pipeAcceptanceActPositions);
        pipeAcceptanceAct.setVolumeWeightRecalculationParams(
                createVolumeWeightRecalculationParams(transshipmentAct.getVolumeWeightRecalculationParams()));

        pipeAcceptanceAct.setOperation(getTransshipmentActOperation(pipeAcceptanceAct));

        return pipeAcceptanceAct;
    }

    private List<TransshipmentActPositionDto> createActPositions(TransshipmentActDto act,
                                                                 TransshipmentActDto baseAct) {
        return getActUndeletedPositions(baseAct)
                .map(p -> TransshipmentActPositionDto.builder()
                        .transshipmentAct(act)
                        .planBatch(p.getPlanBatch())
                        .amount(p.getAmount())
                        .additionalAmounts(p.getAdditionalAmounts())
                        .build())
                .collect(Collectors.toList());
    }

    private Stream<TransshipmentActPositionDto> getActUndeletedPositions(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getPositions()
                .stream()
                .filter(p -> !p.isDeleted());
    }

    private List<VolumeWeightRecalculationParamDto> createVolumeWeightRecalculationParams(
            List<VolumeWeightRecalculationParamDto> volumeWeightRecalculationParams) {
        return volumeWeightRecalculationParams.stream()
                .map(baseParam -> VolumeWeightRecalculationParamDto.builder()
                        .qualityIndicator(baseParam.getQualityIndicator())
                        .stringValue(baseParam.getStringValue())
                        .value(baseParam.getValue())
                        .uom(baseParam.getUom())
                        .build())
                .collect(Collectors.toList());
    }

    private TransshipmentActDto createAcceptanceToCommissionDocument(TransshipmentActDto transshipmentAct) {
        TransshipmentActTypeSearchCriteria searchCriteria = TransshipmentActTypeSearchCriteria.builder()
                .actionType(ActionType.COMMISSION_ACCEPTANCE)
                .build();
        TransshipmentActTypeDto transshipmentActType = transshipmentActTypeService.getAll(searchCriteria)
                .stream()
                .findAny()
                .orElseThrow(() -> new NoSuchElementException("Transshipment act type not found by action type:"
                        + ActionType.COMMISSION_ACCEPTANCE));

        TransshipmentActDto acceptanceToCommissionDocument = TransshipmentActDto.builder()
                .actType(transshipmentActType)
                .cargoType(transshipmentAct.getCargoType())
                .material(transshipmentAct.getMaterial())
                .shipmentCondition(transshipmentAct.getShipmentCondition())
                .number(Constants.WITHOUT_NUMBER)
                .tanker(transshipmentAct.getTanker())
                .date(transshipmentAct.getDate())
                .transshipmentPoint(transshipmentAct.getTransshipmentPoint())
                .approvalStatus(ApprovalStatus.APPROVED)
                .approvalStatusTimestamp(Instant.now())
                .amount(transshipmentAct.getAmount())
                .additionalAmounts(transshipmentAct.getAdditionalAmounts())
                .build();

        List<TransshipmentActPositionDto> acceptanceToCommissionPositions =
                createActPositions(acceptanceToCommissionDocument, transshipmentAct);

        acceptanceToCommissionDocument.setPositions(acceptanceToCommissionPositions);

        acceptanceToCommissionDocument.setOperation(getTransshipmentActOperation(acceptanceToCommissionDocument));

        return acceptanceToCommissionDocument;
    }

    private Operation getTransshipmentActOperation(TransshipmentActDto transshipmentActDto) {
        List<Operation> operations = transshipmentActDto.getPositions()
                .stream()
                .map(p -> p.getPlanBatch() == null
                        ? null
                        : p.getPlanBatch().getBusinessOperation().getId())
                .distinct()
                .map(id ->
                        operationService.getOperationByActionType(transshipmentActDto.getActType().getActionType(), id))
                .distinct()
                .collect(Collectors.toList());

        if (operations.size() > 1) {
            throw new IllegalArgumentException("Incompatible operations in transshipment acts");
        }

        return operations.get(0);
    }

    private Approval getCurrentApprovalStatus(TransshipmentActDto transshipmentAct) {
        return Optional.ofNullable(transshipmentAct.getId())
                .map(transshipmentActs::get)
                .map(TransshipmentAct::getApproval)
                .orElse(null);
    }

    private boolean hasEverBeenApproved(UUID id) {
        return transshipmentActs.hasEverBeenApproved(id);
    }

    //TODO: code duplication, refactor
    private boolean isStatusChanged(Approval.Status currentStatus, ApprovalStatus changed) {
        return (currentStatus == Approval.Status.DRAFT && changed != ApprovalStatus.DRAFT)
                || (currentStatus == Approval.Status.APPROVED && changed != ApprovalStatus.APPROVED);
    }

    public Collection<TransshipmentActPosition> getRequestedEntities(@NonNull UUID integrationRequestId) {
        return requestedPositionsFindQuery.perform(integrationRequestId);
    }

    public Optional<TransshipmentAct> findRequestedEntity(@NonNull UUID integrationRequestId) {
        return requestedActsFindQuery.perform(integrationRequestId)
                .stream()
                .findFirst();
    }

    public Collection<TransshipmentActPosition> getActPositions(@NonNull Collection<String> codes,
                                                                @NonNull EntityCodeType entityCodeType) {
        return transshipmentActs.getActPositions(codes, entityCodeType);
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
        getActPositions(List.of(positionId), EntityCodeType.OUTBOUND)
                .forEach(p -> {
                    p.setExternalCode(EntityCodeType.EXTERNAL, externalCode);
                    transshipmentActs.add(p);
                });
    }

    @Transactional
    public void exportTransshipmentActAdditionalInfo(@NotNull UUID transshipmentActId) {
        integrationRequestService.post(DataFlow.ACT_ADDITIONAL_DOCUMENTS,
                new ExportEntity() {
                    @Override
                    public String getEntityId() {
                        return transshipmentActId.toString();
                    }

                    @Override
                    public Instant getEntityIntegrationVersion() {
                        return null;
                    }
                },
                TransshipmentActIntegrationRequestStatus::new);
    }

    private void exportTransshipmentAct(@NotNull TransshipmentActDto transshipmentAct) {
        integrationRequestService.post(DataFlow.ACTS, transshipmentAct, TransshipmentActIntegrationRequestStatus::new);
    }

    public boolean isIntegrationRequestResponseProcessable(IntegrationRequest integrationRequest,
                                                           IntegrationRequestResponse response) {
        return integrationResponseProcessableCheckQuery.perform(
                integrationRequest, response.getEntityId(), response.getMessageTimestamp());
    }

    public TransshipmentAct getTransshipmentActFor(@NonNull String positionCode) {
        return transshipmentActs.findTransshipmentActBy(positionCode, EntityCodeType.OUTBOUND)
                .orElseThrow(() -> new NoSuchElementException("Unknown position code " + positionCode));
    }

    public boolean hasLinkedTransshipmentActPositions(@NonNull List<UUID> tankerloadPositionIds) {
        return transshipmentActs.hasLinkedTransshipmentActPositions(tankerloadPositionIds);
    }

    public Collection<RequestHistory> getTransshipmentActRequestHistory(UUID id) {
        Collection<String> positionIds = transshipmentActs.get(id)
                .getPositions()
                .stream()
                .map(p -> p.getExternalCode(EntityCodeType.OUTBOUND))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        return integrationRequestHistoryQuery.perform(String.valueOf(id), positionIds, DataFlow.ACTS);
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

    //TODO Refactor this logic to be able to work with search only by additional document
    public List<VolumeWeightRecalculationParamDto> findVolumeWeightRecalcParamsByAdditionalDocument(
            @NonNull UUID excludedActId,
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

    @Transactional
    public RequestResult<TransshipmentAct> markDeleted(@NonNull UUID id) {
        TransshipmentAct transshipmentAct = transshipmentActs.get(id);

        if (transshipmentAct.getApproval().getStatus() != Approval.Status.DRAFT) {
            return RequestResult.buildFailureRequestResult("needToTransferDocumentToDraftStatus");
        }

        if (!hasNonDeletedPositions(transshipmentAct)) {
            return RequestResult.buildFailureRequestResult("selectedRecordHasAlreadyBeenDeleted");
        }

        if (hasLinkedDocuments(id)) {
            return RequestResult.buildFailureRequestResult("unableToDeleteRecordThereAreRelatedDocuments");
        }

        transshipmentAct.getPositions()
                .forEach(p -> p.setDeleted(true));

        TransshipmentAct saved = save(transshipmentAct);

        return RequestResult.buildSuccessRequestResult(saved);
    }

    /**
     * Метод проверяет, что у Первичниго документа есть хотя бы одна неудаленная позиция.
     * @param  transshipmentAct Первичный документ.
     * @return true - если была найдена хотя бы одна неудаленная позиция <br>
     *         иначе false
     */
    private boolean hasNonDeletedPositions(TransshipmentAct transshipmentAct) {
        return transshipmentAct.getPositions()
                .stream()
                .anyMatch(p -> !p.isDeleted());
    }

    public boolean hasLinkedDocuments(UUID id) {
        return transshipmentActHasLinkedDocumentsQuery.perform(id);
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

    public List<ActsDistributionInfo> getActsDistributionInfo(YearMonth month) {
        return actsDistributionInfoQuery.perform(month);
    }
}
