package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestHistoryQuery;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.requests.IntegrationResponseProcessableCheckQuery;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPositionMapper;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPositions;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchIntegrationRequestSearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.common.web.requests.RequestStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionsSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatchIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestResponse;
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
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchService {
    PlanBatches planBatches;
    TankerloadPositions tankerloadPositions;
    PlanBatchMapper mapper;
    TankerloadPositionMapper tankerloadPositionMapper;
    PlanBatchesReportQuery planBatchesReportQuery;
    IntegrationRequestHistoryQuery<PlanBatch> integrationRequestHistoryQuery;
    IntegrationResponseProcessableCheckQuery<PlanBatch> integrationResponseProcessableCheckQuery;
    IntegrationRequestService integrationRequestService;
    TankerloadService tankerloadService;
    RequestedEntitiesFindQuery<PlanBatch> requestedEntitiesFindQuery;
    PlanBatchIntegrationChangesTracker planBatchIntegrationChangesTracker;
    PlanBatchHasLinkedDocumentsQuery planBatchHasLinkedDocumentsQuery;
    PlanBatchHasRequestStatusesQuery planBatchHasRequestStatusesQuery;

    public List<PlanBatchDto> getAll(@NonNull PlanBatchSearchCriteria searchCriteria) {
        return planBatches.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public List<PlanBatchReportDto> getReports(@NonNull PlanBatchSearchCriteria searchCriteria) {
        return planBatchesReportQuery.perform(searchCriteria);
    }

    public PlanBatchDto get(@NonNull Integer id) {
        return mapper.mapToDto(planBatches.get(id));
    }

    @Transactional
    public PlanBatch save(PlanBatch planBatch) {
        return planBatches.add(planBatch);
    }

    @Transactional
    public void save(PlanBatchDto planBatchDto, List<TankerloadPositionDto> positions) {
        PlanBatch previous = planBatchDto.getId() == null
                ? null
                : planBatches.get(planBatchDto.getId());

        if (planBatchDto.getReadinessStatus() != ReadinessStatus.DRAFT) {
            boolean needToUpIntegrationVersion = planBatchIntegrationChangesTracker.isModified(
                    planBatchIntegrationChangesTracker.get(planBatchDto),
                    planBatchIntegrationChangesTracker.get(previous));
            if (needToUpIntegrationVersion) {
                planBatchDto.setIntegrationVersion(Instant.now());
            }
        }

        PlanBatch savedPlanBatch = planBatches.add(mapper.mapToEntity(planBatchDto));
        saveTankerloadPositions(savedPlanBatch, positions);
    }

    private void saveTankerloadPositions(PlanBatch savedPlanBatch, List<TankerloadPositionDto> positionDtos) {
        TankerloadPositionsSearchCriteria searchCriteria = TankerloadPositionsSearchCriteria.builder()
                .planBatchId(savedPlanBatch.getId())
                .build();
        List<TankerloadPositionDto> savedPositions =
                tankerloadService.getAllTankerloadPositions(searchCriteria);

        savedPositions.forEach(s -> {
            if (!positionDtos.contains(s)) {
                tankerloadPositions.remove(s.getId());
            }
        });

        positionDtos.stream()
                .map(tankerloadPositionMapper::mapToEntity)
                .forEach(p -> {
                    p.setPlanBatch(savedPlanBatch);
                    tankerloadPositions.add(p);
                });
    }

    @Transactional
    public RequestResult<PlanBatch> markDeleted(@NonNull Integer id) {
        if (planBatchHasLinkedDocumentsQuery.perform(id)) {
            return RequestResult.buildFailureRequestResult("unableToDeletePlanBatchThereAreRelatedDocuments");
        }

        PlanBatch planBatch = planBatches.get(id);
        planBatch.setDeleted(true);

        if (planBatch.getReadinessStatus() != com.icicall.lukoil.superproject.domain.main.enums.ReadinessStatus.DRAFT) {
            planBatch.setIntegrationVersion(Instant.now());
        }

        save(planBatch);

        if (hasSentRequestStatuses(id)) {
            exportPlanBatch(id);
        }
        return RequestResult.buildSuccessRequestResult(planBatch);
    }

    private boolean hasSentRequestStatuses(Integer id) {
        PlanBatchIntegrationRequestSearchCriteria searchCriteria = PlanBatchIntegrationRequestSearchCriteria.builder()
                .planBatchId(id)
                .requestStatuses(List.of(RequestStatus.SENT, RequestStatus.ERROR, RequestStatus.SUCCESS))
                .build();
        return planBatchHasRequestStatusesQuery.perform(searchCriteria);
    }

    public Collection<PlanBatch> getRequestedEntities(@NonNull UUID integrationRequestId) {
        return requestedEntitiesFindQuery.perform(integrationRequestId);
    }

    @Transactional
    public void updateExternalCode(Integer id, String externalCode) {
        //TODO: check message order
        PlanBatch planBatch = planBatches.get(id);
        if (planBatch != null) {
            planBatch.setExternalCode(externalCode);
            planBatches.add(planBatch);
        }
    }

    public boolean hasLinkedDocuments(@NonNull Integer planBatchId) {
        return planBatchHasLinkedDocumentsQuery.perform(planBatchId);
    }

    public Collection<RequestHistory> getPlanBatchRequestHistory(int id) {
        return integrationRequestHistoryQuery.perform(String.valueOf(id), DataFlow.PLAN_BATCHES);
    }

    @Transactional
    public void exportPlanBatch(@NotNull Integer planBatchId) {
        integrationRequestService.post(DataFlow.PLAN_BATCHES, get(planBatchId), PlanBatchIntegrationRequestStatus::new);
    }

    @Transactional
    public void exportPlanBatches(@NotNull List<Integer> planBatchIds) {
        integrationRequestService.post(DataFlow.PLAN_BATCHES,
                planBatches.getAsExportEntities(planBatchIds),
                PlanBatchIntegrationRequestStatus::new);
    }

    public boolean isIntegrationRequestResponseProcessable(IntegrationRequest integrationRequest,
                                                           IntegrationRequestResponse response) {
        return integrationResponseProcessableCheckQuery.perform(
                integrationRequest, response.getEntityId(), response.getMessageTimestamp());
    }
}
