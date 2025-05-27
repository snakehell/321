package com.icicall.lukoil.superproject.application.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrdersSearchCriteria;
import lombok.NonNull;

public interface PlannedOrderAlreadyExistsInTheSamePeriodQuery {
    boolean perform(@NonNull PlannedOrdersSearchCriteria searchCriteria);
}
