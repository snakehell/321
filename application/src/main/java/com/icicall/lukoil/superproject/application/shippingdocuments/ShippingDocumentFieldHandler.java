package com.icicall.lukoil.superproject.application.shippingdocuments;

import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.OrderService;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ServicePayment;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.Optional;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;

@Component
@RequiredArgsConstructor
public class ShippingDocumentFieldHandler {
    final TransportHubService transportHubService;

    public Optional<BigDecimal> defineQuantityIn(ShippingDocument shippingDocument) {
        return shippingDocument.getServices()
                .stream()
                .min(Comparator.comparing(OrderService::getProviderSerialNumber)
                        .thenComparing(OrderService::getServiceSerialNumber))
                .map(OrderService::getQuantityIn);
    }

    public Optional<BigDecimal> defineQuantityOut(ShippingDocument shippingDocument) {
        return shippingDocument.getServices()
                .stream()
                .max(Comparator.comparing(OrderService::getProviderSerialNumber)
                        .thenComparing(OrderService::getServiceSerialNumber))
                .map(OrderService::getQuantityOut);
    }

    public Optional<RouteNode> defineDestinationPoint(ShippingDocument shippingDocument) {
        BusinessOperation businessOperation = shippingDocument.getPlanBatch().getBusinessOperation();

        if (businessOperation.isTransportable()
                && SEA.equals(businessOperation.getShipmentCondition().getCode())) {
            return transportHubService.findTransshipmentUnitFor(shippingDocument.getPlanBatch().getDeparturePort(),
                            KsssCodeConstants.ShipmentCondition.PIPE,
                            shippingDocument.getPlanBatch().getCargoType())
                    .or(() -> Optional.ofNullable(shippingDocument.getPlanBatch().getDeparturePort()));
        } else {
            return Optional.ofNullable(shippingDocument.getDestinationPoint());
        }
    }

    public BigDecimal calcTariff(ServicePayment servicePayment) {
        if (servicePayment.getPaymentSum() == null) {
            return null;
        }

        BigDecimal quantity = servicePayment.isHeadLossCalculated()
                ? servicePayment.getQuantityIn()
                : servicePayment.getQuantityOut();

        return servicePayment.getPaymentSum()
                .divide(quantity, 2, RoundingMode.HALF_UP);
    }
}
