package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.operations.OperationService;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestHistoryQuery;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.requests.IntegrationResponseProcessableCheckQuery;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypeService;
import com.icicall.lukoil.superproject.application.utils.Constants;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.PreviousStageTransshipmentActData;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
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
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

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
    TransshipmentActMapper mapper;
    IntegrationRequestService integrationRequestService;
    OperationService operationService;
    TransshipmentActTypeService transshipmentActTypeService;
    TransportHubService transportHubService;
    ShipmentConditionService shipmentConditionService;

    TransshipmentActPositionMapper positionMapper;

    public List<TransshipmentActDto> getActs(@NotNull TransshipmentActSearchCriteria searchCriteria) {
        return transshipmentActs.getActs(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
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

                integrationRequestService.post(DataFlow.ACTS, savedPipeAcceptanceAct,
                        TransshipmentActIntegrationRequestStatus::new);

                transshipmentActDto.getPositions()
                        .stream()
                        .filter(p -> !p.isDeleted())
                        .forEach(p -> p.setPreviousTransshipmentAct(pipeAcceptanceAct));
            }
        }

        TransshipmentActDto saved = mapper.mapToDto(transshipmentActs.add(mapper.mapToEntity(transshipmentActDto)));

        if (statusChangedToApproval) {
            integrationRequestService.post(DataFlow.ACTS, saved, TransshipmentActIntegrationRequestStatus::new);

            if ((transshipmentActDto.getShipmentCondition().isRailway()
                    || transshipmentActDto.getShipmentCondition().isSea()
                    || transshipmentActDto.getShipmentCondition().isPipe())
                    && transshipmentActDto.getOperation() == Operation.RECEIPT
                    && hasOnlyOnePositionWithCommissionOilExportPlanBatch(transshipmentActDto)) {

                if (!everBeenApproved) {
                    TransshipmentActDto acceptanceToCommissionDocument =
                            createAcceptanceToCommissionDocument(transshipmentActDto);

                    TransshipmentActDto savedAcceptanceDocument = mapper.mapToDto(transshipmentActs.add(
                            mapper.mapToEntity(acceptanceToCommissionDocument)));

                    integrationRequestService.post(DataFlow.ACTS, savedAcceptanceDocument,
                            TransshipmentActIntegrationRequestStatus::new);

                } else {
                    return RequestResult.buildSuccessRequestResult(saved, "checkRelatedAcceptanceDocument");
                }
            }
        }
        return RequestResult.buildSuccessRequestResult(saved);
    }

    private String validate(TransshipmentActDto transshipmentAct) {
        if (transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT
                && transshipmentAct.getActType().getActionType() == ActionType.RECEIPT) {
            if (!transshipmentAct.getActType().isOutside()
                    && isAllPositionsMustFillPreviousAct(transshipmentAct)
                    && isThereAnyPositionWithEmptyPreviousAct(transshipmentAct)) {
                return "allPositionsDocumentMustHaveFilledPreviousTransshipmentAct";
            }
        }

        return null;
    }

    /**
     * Метод определяет, должны ли все позиции Первичного документа иметь заполненное поле
     * отгрузки в {@link TransshipmentActPositionDto}.
     *
     * @return true - если был найден существующий Первичный документ с типом Акт-приема
     *         у которого позиция хранит отгрузку из коллекции {@code shipmentIds}
     *         и где поле {@code previousTransshipmentAct} == null в найденном документе <br>
     *         иначе false
     */
    private boolean isAllPositionsMustFillPreviousAct(TransshipmentActDto transshipmentAct) {
        var shipmentIds = transshipmentAct.getPositions()
                .stream()
                .filter(pos -> !pos.isDeleted())
                .map(TransshipmentActPositionDto::getShipment)
                .filter(Objects::nonNull)
                .map(ShipmentDto::getId)
                .collect(Collectors.toSet());

        if (CollectionUtils.isEmpty(shipmentIds)) {
            return false;
        }

        var searchCriteria = TransshipmentActSearchCriteria.builder()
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
                .anyMatch(this::isAllPositionsWithEmptyPreviousTransshipmentAct);
    }

    private boolean isAllPositionsWithEmptyPreviousTransshipmentAct(TransshipmentActDto act) {
        return act.getPositions()
                .stream()
                .filter(pos -> !pos.isDeleted())
                .allMatch(pos -> pos.getPreviousTransshipmentAct() == null);
    }

    private boolean isThereAnyPositionWithEmptyPreviousAct(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getPositions()
                .stream()
                .filter(pos -> !pos.isDeleted())
                .anyMatch(pos -> pos.getPreviousTransshipmentAct() == null);
    }

    private boolean isNeedToCreatePipeAcceptanceAct(TransshipmentActDto transshipmentAct) {
        return isBillOfLandingDocumentType(transshipmentAct)
                && isSameCommissionOilWithTransportationBySeaPositions(transshipmentAct)
                && isAllPositionsWithEmptyPreviousTransshipmentAct(transshipmentAct);
    }

    private boolean isStatusChangedToApproval(TransshipmentActDto transshipmentAct, Approval currentApproval) {
        return transshipmentAct.getApprovalStatus() == ApprovalStatus.APPROVED
                && (currentApproval == null || currentApproval.getStatus() == Approval.Status.DRAFT);
    }

    private boolean isSameCommissionOilWithTransportationBySeaPositions(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .map(TransshipmentActPositionDto::getPlanBatch)
                .allMatch(this::isCommissionOilWithTransportationBySea);
    }

    private boolean isCommissionOilWithTransportationBySea(PlanBatchDto planBatch) {
        return planBatch != null
                && planBatch.getPlanBatchType() == COMMISSION_OIL_WITH_TRANSPORTATION
                && planBatch.getBusinessOperation().getShipmentCondition().isSea();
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

        List<TransshipmentActPositionDto> transshipmentActPositions = transshipmentAct.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .collect(toList());

        PlanBatchDto planBatch = transshipmentActPositions.get(0).getPlanBatch();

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
                createPipeAcceptanceActPositions(pipeAcceptanceAct, transshipmentActPositions);

        pipeAcceptanceAct.setPositions(pipeAcceptanceActPositions);
        pipeAcceptanceAct.setVolumeWeightRecalculationParams(
                createVolumeWeightRecalculationParams(transshipmentAct.getVolumeWeightRecalculationParams()));

        pipeAcceptanceAct.setOperation(getTransshipmentActOperation(pipeAcceptanceAct));

        return pipeAcceptanceAct;
    }

    private List<TransshipmentActPositionDto> createPipeAcceptanceActPositions(
            TransshipmentActDto pipeAcceptanceAct,
            List<TransshipmentActPositionDto> basePositions) {

        List<TransshipmentActPositionDto> pipeAcceptanceActPositions = new ArrayList<>();

        for (TransshipmentActPositionDto basePosition : basePositions) {
            TransshipmentActPositionDto position = TransshipmentActPositionDto.builder()
                    .transshipmentAct(pipeAcceptanceAct)
                    .planBatch(basePosition.getPlanBatch())
                    .amount(basePosition.getAmount())
                    .additionalAmounts(basePosition.getAdditionalAmounts())
                    .build();

            pipeAcceptanceActPositions.add(position);
        }
        return pipeAcceptanceActPositions;
    }

    private List<VolumeWeightRecalculationParamDto> createVolumeWeightRecalculationParams(
            List<VolumeWeightRecalculationParamDto> volumeWeightRecalculationParams) {

        List<VolumeWeightRecalculationParamDto> pipeAcceptanceParams = new ArrayList<>();

        for (VolumeWeightRecalculationParamDto baseParam : volumeWeightRecalculationParams) {
            VolumeWeightRecalculationParamDto param = VolumeWeightRecalculationParamDto.builder()
                    .id(UUID.randomUUID())
                    .qualityIndicator(baseParam.getQualityIndicator())
                    .stringValue(baseParam.getStringValue())
                    .value(baseParam.getValue())
                    .uom(baseParam.getUom())
                    .build();

            pipeAcceptanceParams.add(param);
        }
        return pipeAcceptanceParams;
    }

    private boolean hasOnlyOnePositionWithCommissionOilExportPlanBatch(TransshipmentActDto transshipmentAct) {
        List<TransshipmentActPositionDto> filtered = transshipmentAct.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .collect(toList());

        if (filtered.size() != 1) {
            return false;
        }

        PlanBatchDto planBatch = filtered.get(0).getPlanBatch();
        return planBatch != null
                && planBatch.getBusinessOperation().getPlanBatchType() == COMMISSION_OIL_WITHOUT_TRANSPORTATION;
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

        TransshipmentActPositionDto basePosition = transshipmentAct.getPositions().get(0);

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
                .amount(basePosition.getAmount())
                .build();

        TransshipmentActPositionDto acceptancePosition = TransshipmentActPositionDto.builder()
                .transshipmentAct(acceptanceToCommissionDocument)
                .planBatch(basePosition.getPlanBatch())
                .amount(basePosition.getAmount())
                .build();

        acceptanceToCommissionDocument.getPositions().add(acceptancePosition);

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

    public Optional<TransshipmentActDto> findActByTankerloadPositionId(@NonNull UUID tankerloadPositionId) {
        return transshipmentActs.findActByTankerloadPositionId(tankerloadPositionId)
                .map(mapper::mapToDto);
    }

    @Transactional
    public TransshipmentAct updateExternalCode(String positionId, String externalCode) {
        return getActPositions(List.of(positionId), EntityCodeType.OUTBOUND)
                .stream()
                .peek(p -> {
                    p.setExternalCode(EntityCodeType.EXTERNAL, externalCode);
                    transshipmentActs.add(p);
                })
                .findFirst()
                .map(TransshipmentActPosition::getTransshipmentAct)
                .orElseThrow(() -> new NoSuchElementException("Unknown answered entity id " + positionId));
    }

    @Transactional
    public void remove(@NonNull TransshipmentActDto transshipmentAct) {
        transshipmentActs.remove(mapper.mapToEntity(transshipmentAct));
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
     */
    public Map<TransshipmentActDto, List<TransshipmentActPositionDto>> getPositionVolumes(Set<UUID> actsIds) {
        Collection<TransshipmentActPosition> positions = transshipmentActs.getActPositionsForVolumes(actsIds);
        return positions.stream()
                .map(positionMapper::mapToDto)
                .collect(Collectors.groupingBy(TransshipmentActPositionDto::getPreviousTransshipmentAct, toList()));
    }
}
