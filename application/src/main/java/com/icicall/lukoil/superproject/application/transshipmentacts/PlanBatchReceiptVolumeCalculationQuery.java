package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.planbatches.TransshipmentActsFreightCostInfo;

import javax.validation.constraints.NotNull;

public interface PlanBatchReceiptVolumeCalculationQuery {
    TransshipmentActsFreightCostInfo perform(@NotNull Integer planBatchId, boolean preliminaryCalc);
}
