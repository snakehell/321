package com.icicall.lukoil.superproject.application.planbatches;

import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;

public interface PlanBatchWithSuccessfulFreightCostExportStatusQuery {
    List<Integer> perform(@NotNull Collection<Integer> planBatchesIds);
}
