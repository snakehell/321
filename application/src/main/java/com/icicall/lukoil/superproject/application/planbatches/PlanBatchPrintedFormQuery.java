package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchPrintedForm;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface PlanBatchPrintedFormQuery {

    List<PlanBatchPrintedForm> perform(@NotNull PlanBatchSearchCriteria searchCriteria);
}
