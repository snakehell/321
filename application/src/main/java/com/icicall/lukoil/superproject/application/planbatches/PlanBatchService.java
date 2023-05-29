package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderMapper;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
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
        planBatches.add(planBatchMapper.mapToEntity(planBatchDto));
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
