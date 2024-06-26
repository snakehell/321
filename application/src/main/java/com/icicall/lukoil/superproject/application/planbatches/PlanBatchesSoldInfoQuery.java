package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSoldInfo;
import lombok.NonNull;

public interface PlanBatchesSoldInfoQuery {

    PlanBatchSoldInfo getSoldInfo(@NonNull PlanBatchSearchCriteria searchCriteria);
}
