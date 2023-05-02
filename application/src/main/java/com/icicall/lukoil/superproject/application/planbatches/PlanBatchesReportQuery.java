package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface PlanBatchesReportQuery {

    List<PlanBatchReportDto> perform(@NotNull PlanBatchSearchCriteria searchCriteria);
}
