package com.icicall.lukoil.superproject.application.transporthubs;

import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.NonNull;

import java.util.Optional;

public interface TransportHubs {

    Optional<RouteNode> findTransshipmentUnitFor(@NonNull RouteNode arrivalPoint,
                                                 @NonNull String transshipmentShipmentConditionCode,
                                                 @NonNull CargoType cargoType);
}
