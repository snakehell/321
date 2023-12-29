package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface PlanBatchRelatedParentFindQuery {
    List<PlanBatch> perform(@NotNull Integer id);
}
