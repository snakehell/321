package com.icicall.lukoil.superproject.application.shippingdocuments;

import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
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
                .filter(s -> s.getPayments() != null && !s.getPayments().isEmpty())
                .flatMap(s -> s.getPayments().stream())
                .filter(p -> p.getRelatedServicePayment() == null)
                .min(Comparator.<ServicePayment, Integer>comparing(p -> p.getOrderService().getProviderSerialNumber())
                        .thenComparing(p -> p.getOrderService().getServiceSerialNumber())
                        .thenComparing(ServicePayment::getQuantityOut, Comparator.reverseOrder()))
                .map(ServicePayment::getQuantityIn);
    }

    public Optional<BigDecimal> defineQuantityOut(ShippingDocument shippingDocument) {
        return shippingDocument.getServices()
                .stream()
                .filter(s -> s.getPayments() != null && !s.getPayments().isEmpty())
                .flatMap(s -> s.getPayments().stream())
                .filter(p -> p.getRelatedServicePayment() == null)
                .max(Comparator.<ServicePayment, Integer>comparing(p -> p.getOrderService().getProviderSerialNumber())
                        .thenComparing(p -> p.getOrderService().getServiceSerialNumber())
                        .thenComparing(ServicePayment::getQuantityOut, Comparator.reverseOrder()))
                .map(ServicePayment::getQuantityOut);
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
