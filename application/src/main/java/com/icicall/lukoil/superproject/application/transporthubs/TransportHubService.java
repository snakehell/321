package com.icicall.lukoil.superproject.application.transporthubs;

import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportHubService {
    TransportHubs transportHubs;
    RouteNodeMapper routeNodeMapper;

    public Optional<RouteNode> findTransshipmentUnitFor(@NonNull RouteNode arrivalPoint,
                                                        @NonNull String transshipmentShipmentConditionCode,
                                                        @NonNull CargoType cargoType) {

        return transportHubs.findTransshipmentUnitFor(arrivalPoint.getId(),
                transshipmentShipmentConditionCode,
                cargoType.name());
    }

    public Optional<RouteNodeDto> findTransshipmentUnitFor(
            @NonNull RouteNodeDto arrivalPoint,
            @NonNull String transshipmentShipmentConditionCode,
            @NonNull com.icicall.lukoil.superproject.common.web.cargomovement.CargoType cargoType) {

        return transportHubs.findTransshipmentUnitFor(arrivalPoint.getId(),
                        transshipmentShipmentConditionCode,
                        cargoType.name())
                .map(routeNodeMapper::mapToDto);
    }
}
