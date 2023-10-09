package com.icicall.lukoil.superproject.integration.transportationorders;

import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Optional;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;

@Component
@RequiredArgsConstructor
public class TransportationOrderFieldMapper {
    final TransportHubService transportHubService;

    public Optional<BigDecimal> defineQuantityIn(TransportationOrder transportationOrder) {
        return transportationOrder.getServices()
                .stream()
                .min(Comparator.comparing(OrderService::getProviderSerialNumber)
                        .thenComparing(OrderService::getServiceSerialNumber))
                .map(OrderService::getQuantityIn);
    }

    public Optional<BigDecimal> defineQuantityOut(TransportationOrder transportationOrder) {
        return transportationOrder.getServices()
                .stream()
                .max(Comparator.comparing(OrderService::getProviderSerialNumber)
                        .thenComparing(OrderService::getServiceSerialNumber))
                .map(OrderService::getQuantityOut);
    }

    public Optional<RouteNode> defineDestinationPoint(TransportationOrder transportationOrder) {
        BusinessOperation businessOperation = transportationOrder.getPlanBatch().getBusinessOperation();

        if (businessOperation.isTransportable()
                && SEA.equals(businessOperation.getShipmentCondition().getCode())) {
            return transportHubService.findTransshipmentUnitFor(transportationOrder.getPlanBatch().getDeparturePort(),
                            KsssCodeConstants.ShipmentCondition.PIPE,
                            transportationOrder.getPlanBatch().getCargoType())
                    .or(() -> Optional.ofNullable(transportationOrder.getPlanBatch().getDeparturePort()));
        } else {
            return Optional.ofNullable(transportationOrder.getDestinationPoint());
        }
    }
}
