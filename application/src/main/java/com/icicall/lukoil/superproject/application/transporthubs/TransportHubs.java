package com.icicall.lukoil.superproject.application.transporthubs;

import com.icicall.lukoil.superproject.common.transporthubs.TransportationRouteNodeData;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.transporthubs.TransportHub;
import lombok.NonNull;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface TransportHubs {

    TransportHub get(UUID id);

    TransportHub add(TransportHub transportHub);

    default List<RouteNode> findRouteNodesFor(@NonNull UUID transportHubId, @NonNull String cargoTypeName) {
        return findRouteNodesFor(transportHubId, cargoTypeName, null);
    }

    List<RouteNode> findRouteNodesFor(@NonNull UUID transportHubId,
                                      @NonNull String cargoTypeName,
                                      String transportationTypeName);

    Optional<RouteNode> findTransshipmentUnitFor(@NonNull UUID arrivalPointId,
                                                 @NonNull String transshipmentShipmentConditionCode,
                                                 @NonNull String cargoTypeName);

    List<RouteNode> findTransshipmentUnitsFor(@NonNull UUID arrivalPointId,
                                              String transshipmentShipmentConditionCode,
                                              @NonNull String cargoTypeName);

    Set<TransportationRouteNodeData> findTransportRouteNodes(@NonNull Collection<UUID> routeNodesIds);
}
