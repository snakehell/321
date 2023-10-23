package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.application.operations.OperationService;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestHistoryQuery;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.requests.IntegrationResponseProcessableCheckQuery;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.PreviousStageTransshipmentActData;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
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

import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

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
    public void save(TransshipmentActDto transshipmentActDto) {
        Approval currentApproval = Optional.ofNullable(transshipmentActDto.getId())
                .map(transshipmentActs::get)
                .map(TransshipmentAct::getApproval)
                .orElse(null);

        if (currentApproval == null
                || currentApproval.getStatus() == null
                || isStatusChanged(currentApproval.getStatus(), transshipmentActDto.getApprovalStatus())) {
            Instant currentTimestamp = Instant.now();
            transshipmentActDto.setApprovalStatusTimestamp(currentTimestamp);
        }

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

        transshipmentActDto.setOperation(operations.get(0));

        TransshipmentActDto saved = mapper.mapToDto(transshipmentActs.add(mapper.mapToEntity(transshipmentActDto)));

        if (transshipmentActDto.getApprovalStatus() == ApprovalStatus.APPROVED
                && (currentApproval == null || currentApproval.getStatus() == Approval.Status.DRAFT)) {
            integrationRequestService.post(DataFlow.ACTS, saved, TransshipmentActIntegrationRequestStatus::new);
        }
    }

    @Transactional
    public void saveOutsiteAct(TransshipmentActDto transshipmentActDto) {
        transshipmentActs.add(mapper.mapToEntity(transshipmentActDto));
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
}
