package com.icicall.lukoil.superproject.application.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrdersSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.plannedorders.PlannedOrder;

import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface PlannedOrders {
    Optional<PlannedOrder> find(@NotNull PlannedOrdersSearchCriteria searchCriteria);

    PlannedOrder add(PlannedOrder plannedOrder);

    PlannedOrder get(UUID id);

    Collection<Integer> getVersions(@NotNull PlannedOrdersSearchCriteria searchCriteria);
}
