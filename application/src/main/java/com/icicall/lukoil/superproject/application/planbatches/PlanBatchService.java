package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderMapper;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderMapper;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchService {
    PlanBatches planBatches;
    PlanBatchMapper planBatchMapper;
    TransportationOrderMapper transportationOrderMapper;
    PlanBatchesReportQuery planBatchesReportQuery;
    IntegrationRequestService integrationRequestService;
    RequestedEntitiesFindQuery<PlanBatch> requestedEntitiesFindQuery;

    public List<PlanBatchDto> getAll(@NonNull PlanBatchSearchCriteria searchCriteria) {
        return planBatches.getAll(searchCriteria)
                .stream()
                .map(planBatchMapper::mapToDto)
                .collect(Collectors.toList());
    }

    public List<PlanBatchReportDto> getReports(@NonNull PlanBatchSearchCriteria searchCriteria) {
        return planBatchesReportQuery.perform(searchCriteria);
    }

    public PlanBatchDto get(@NonNull Integer id) {
        return planBatchMapper.mapToDto(planBatches.get(id));
    }

    @Transactional
    public void save(PlanBatchDto planBatchDto) {
        Approval currentApproval = planBatchDto.getId() == null
                ? null
                : planBatches.get(planBatchDto.getId()).getApproval();

        PlanBatch mapped = planBatchMapper.mapToEntity(planBatchDto);

        //TODO: move to mapper?
        if (currentApproval == null
                || currentApproval.getStatus() == null
                || currentApproval.getStatus() != mapped.getApproval().getStatus()) {
            Instant currentTimestamp = Instant.now();
            mapped.getApproval()
                    .setTimestamp(currentTimestamp);
            planBatchDto.setApprovalStatusTimestamp(currentTimestamp);
        }

        planBatches.add(mapped);

        if (planBatchDto.getApprovalStatus() == ApprovalStatus.APPROVED
                && (currentApproval == null || currentApproval.getStatus() == Approval.Status.DRAFT)) {
            integrationRequestService.post(DataFlow.PLAN_BATCHES, planBatchDto);
        }
    }

    public Collection<PlanBatch> getRequestedEntities(@NonNull UUID integrationRequestId) {
        return requestedEntitiesFindQuery.perform(integrationRequestId);
    }

    @Transactional
    public void updateExternalCode(Integer id, String externalCode) {
        //TODO: check message order
        PlanBatch planBatch = planBatches.get(id);
        planBatch.setExternalCode(externalCode);
        planBatches.add(planBatch);
    }

    @Transactional
    public PlanBatch save(PlanBatch planBatch) {
        return planBatches.add(planBatch);
    }

    public TransportationOrderDto getLastLinkedTransportationOrder(@NonNull Integer planBatchId) {
        Optional<TransportationOrder> lastLinkedTransportationOrder =
                planBatches.findLastLinkedTransportationOrder(planBatchId);

        return lastLinkedTransportationOrder
                .map(transportationOrderMapper::mapToDto)
                .orElse(null);
    }
}
