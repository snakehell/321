package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadMapper;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPositionMapper;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPositions;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadsForAddingToPlanBatchQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    TankerloadMapper tankerloadMapper;
    TankerloadPositionMapper tankerloadPositionMapper;
    PlanBatchesReportQuery planBatchesReportQuery;
    IntegrationRequestHistoryQuery integrationRequestHistoryQuery;
    IntegrationRequestService integrationRequestService;
    RequestedEntitiesFindQuery<PlanBatch> requestedEntitiesFindQuery;
    TankerloadsForAddingToPlanBatchQuery tankerloadsForAddingToPlanBatchQuery;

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
    public void save(PlanBatchDto planBatchDto) {
        Approval currentApproval = planBatchDto.getId() == null
                ? null
                : planBatches.get(planBatchDto.getId()).getApproval();

        //TODO: move to mapper?
        if (currentApproval == null
                || currentApproval.getStatus() == null
                || isStatusChanged(currentApproval.getStatus(), planBatchDto.getApprovalStatus())) {
            Instant currentTimestamp = Instant.now();
            planBatchDto.setApprovalStatusTimestamp(currentTimestamp);
        }

        List<TankerloadPositionDto> positions = planBatchDto.getTankerloadPositions();

        PlanBatchDto initialPlanBatch = null;
        if (planBatchDto.getId() != null) {
            initialPlanBatch = mapper.mapToDto(planBatches.get(planBatchDto.getId()));
        }

        PlanBatchDto saved = mapper.mapToDto(planBatches.add(mapper.mapToEntity(planBatchDto)));

        updateTankerLoadPositions(initialPlanBatch, saved, positions);

        if (planBatchDto.getApprovalStatus() == ApprovalStatus.APPROVED
                && (currentApproval == null || currentApproval.getStatus() == Approval.Status.DRAFT)) {
            integrationRequestService.post(DataFlow.PLAN_BATCHES, saved);
        }
    }

    @Transactional
    public void updateTankerLoadPositions(PlanBatchDto initialPlanBatch, PlanBatchDto saved,
                                          List<TankerloadPositionDto> positions) {
        if (initialPlanBatch != null) {
            for (TankerloadPositionDto tankerloadPosition : initialPlanBatch.getTankerloadPositions()) {
                tankerloadPositions.remove(tankerloadPosition.getId());
            }
        }
        positions.forEach(p -> {
            p.setPlanBatch(saved);
            tankerloadPositions.add(tankerloadPositionMapper.mapToEntity(p));
        });
    }

    private boolean isStatusChanged(Approval.Status currentStatus, ApprovalStatus changed) {
        return (currentStatus == Approval.Status.DRAFT && changed != ApprovalStatus.DRAFT)
                || (currentStatus == Approval.Status.APPROVED && changed != ApprovalStatus.APPROVED);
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

    public Collection<RequestHistory> getPlanBatchRequestHistory(int id) {
        return integrationRequestHistoryQuery.perform(String.valueOf(id));
    }

    public List<TankerloadDto> getAvailableTankerloads(PlanBatchDto planBatch) {
        return tankerloadsForAddingToPlanBatchQuery.perform(planBatch)
                .stream()
                .map(tankerloadMapper::mapToDto)
                .collect(Collectors.toList());
    }
}
