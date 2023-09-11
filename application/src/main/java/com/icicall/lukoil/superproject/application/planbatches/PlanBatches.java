package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import lombok.NonNull;

import java.util.Collection;

public interface PlanBatches {

    Collection<PlanBatch> getAll(@NonNull PlanBatchSearchCriteria searchCriteria);

    PlanBatch get(@NonNull Integer id);

    PlanBatch add(PlanBatch planBatch);

    Collection<ExportEntity> getAsExportEntities(Collection<Integer> planBatchIds);
}
