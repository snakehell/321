package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchPrintedForm;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;

import javax.validation.constraints.NotNull;
import java.util.Collection;

public interface PlanBatchCustomizablePrintedFormQuery {
    Collection<PlanBatchPrintedForm> perform(@NotNull PlanBatchSearchCriteria searchCriteria);
}
