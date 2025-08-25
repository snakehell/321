package com.icicall.lukoil.superproject.application.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrdersSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.plannedorders.PlannedOrder;
import com.icicall.lukoil.superproject.domain.main.plannedorders.PlannedOrderItem;
import com.icicall.lukoil.superproject.domain.main.plannedorders.ProducerRouteNode;
import com.icicall.lukoil.superproject.domain.main.plannedorders.Setting;
import com.icicall.lukoil.superproject.domain.main.plannedorders.SettingSalesPlace;
import lombok.NonNull;

import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlannedOrders {
    Optional<PlannedOrder> find(@NotNull PlannedOrdersSearchCriteria searchCriteria);

    PlannedOrder add(PlannedOrder plannedOrder);

    PlannedOrder get(UUID id);

    Collection<Integer> getVersions(@NotNull PlannedOrdersSearchCriteria searchCriteria);

    List<PlannedOrderItem> getItems(@NonNull UUID plannedOrderId, @NonNull String username);

    List<Setting> getSettings(@NonNull UUID plannedOrderId);

    List<ProducerRouteNode> getProducerRouteNodes(@NonNull UUID plannedOrderId, @NonNull String username);

    List<SettingSalesPlace> getSettingSalesPlaces(@NonNull UUID plannedOrderId, @NonNull String username);

    void remove(@NonNull PlannedOrder plannedOrder);
}
