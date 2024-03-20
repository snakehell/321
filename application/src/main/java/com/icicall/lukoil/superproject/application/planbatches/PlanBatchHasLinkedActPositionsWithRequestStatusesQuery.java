package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchIntegrationRequestSearchCriteria;
import lombok.NonNull;

public interface PlanBatchHasLinkedActPositionsWithRequestStatusesQuery {

    boolean perform(@NonNull PlanBatchIntegrationRequestSearchCriteria searchCriteria);
}
