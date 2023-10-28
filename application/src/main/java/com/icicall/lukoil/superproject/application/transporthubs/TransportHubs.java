package com.icicall.lukoil.superproject.application.transporthubs;

import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.NonNull;

import java.util.Optional;
import java.util.UUID;

public interface TransportHubs {

    Optional<RouteNode> findTransshipmentUnitFor(@NonNull UUID arrivalPointId,
                                                 @NonNull String transshipmentShipmentConditionCode,
                                                 @NonNull String cargoTypeName);
}
