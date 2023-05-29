package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;

public interface PlanBatches {

    Collection<PlanBatch> getAll(@NonNull PlanBatchSearchCriteria searchCriteria);

    PlanBatch get(@NonNull Integer id);

    PlanBatch add(PlanBatch planBatch);

    Optional<TransportationOrder> findLastLinkedTransportationOrder(@NonNull Integer planBatchId);
}
