package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.common.planbatches.PlanBatchShippingDocumentShortData;

import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;

public interface PlanBatchWithSuccessfulFreightCostExportStatusQuery {
    List<PlanBatchShippingDocumentShortData> perform(@NotNull Collection<Integer> planBatchesIds);
}
