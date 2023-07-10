package com.icicall.lukoil.superproject.integration.paymentassignments;

import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;
import com.icicall.lukoil.superproject.domain.main.transportationorders.ServicePayment;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class ConvertTransportationOrderToPaymentAssignmentDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<TransportationOrder>, Collection<PaymentAssignmentDto>> {
    @Override
    public Collection<PaymentAssignmentDto> convert(
            Collection<TransportationOrder> transportationOrders, ExportResult.Builder exportResult) {
        return transportationOrders.stream()
                .flatMap(t -> {
                    Map<String, PaymentAssignmentDto> paymentAssignments = new HashMap<>();
                    t.getServices()
                            .forEach(s -> s.getPayments()
                                    .forEach(p -> {
                                        PaymentAssignmentDto paymentAssignment = paymentAssignments.computeIfAbsent(
                                                p.getCurrency().getCode(), c -> buildPaymentAssignment(t));
                                        PaymentAssignmentPositionDto position = buildPosition(p);
                                        paymentAssignment.getPositions().add(position);
                                    }));

                    //TODO: check fields - compounded sign and route

                    return paymentAssignments.values().stream();
                })
                .collect(Collectors.toList());
    }

    private PaymentAssignmentDto buildPaymentAssignment(TransportationOrder transportationOrder) {
        PaymentAssignmentDto paymentAssignment = new PaymentAssignmentDto();

        paymentAssignment.setId(transportationOrder.getId().toString());
        paymentAssignment.setNumber(transportationOrder.getPaymentAssignmentNumber());
        paymentAssignment.setDate(transportationOrder.getPaymentAssignmentDate());
        paymentAssignment.setPlanBatchCode(transportationOrder.getPlanBatch().getId().toString());
        paymentAssignment.setMaterialCode(transportationOrder.getMaterial().getCode());
        paymentAssignment.setQuantityIn(getQuantityIn(transportationOrder));
        paymentAssignment.setQuantityOut(getQuantityOut(transportationOrder));
        paymentAssignment.setUomCode(KsssCodeConstants.Uom.TON);
        //TODO: replace with external code
        paymentAssignment.setRouteCode(transportationOrder.getRoute().getId().toString());
        paymentAssignment.setShippingPeriod(transportationOrder.getShippingPeriod().atEndOfMonth());
        paymentAssignment.setPurchaseContractRegistryNumber(
                transportationOrder.getTransportationContract().getRegistryNumber());
        paymentAssignment.setTransportationOrderExternalCode(transportationOrder.getNumber());
        paymentAssignment.setCompoundSign(transportationOrder.getCompounding());
        paymentAssignment.setPositions(new ArrayList<>());

        return paymentAssignment;
    }

    private PaymentAssignmentPositionDto buildPosition(ServicePayment servicePayment) {
        PaymentAssignmentPositionDto dto = new PaymentAssignmentPositionDto();

        dto.setId(servicePayment.getId().toString());

        if (servicePayment.getPaymentAssignmentOrderNumber() != null) {
            dto.setDocumentPostfix(servicePayment.getPaymentAssignmentOrderNumber().toString());
        }

        dto.setServiceProviderCode(servicePayment.getOrderService().getServiceProvider().getCode());
        dto.setServiceCode(servicePayment.getService().getCode());
        dto.setUomCode(KsssCodeConstants.Uom.TON);
        dto.setCurrencyCode(servicePayment.getCurrency().getCode());
        dto.setQuantityIn(servicePayment.getQuantityIn());
        dto.setQuantityOut(servicePayment.getQuantityOut());
        dto.setTariff(servicePayment.getTariffRate());
        dto.setPaymentSum(servicePayment.getPaymentSum());
        dto.setVat(servicePayment.getTaxSum());

        if (servicePayment.getTaxRate() != null) {
            dto.setVatRate(servicePayment.getTaxRate().intValue());
        }

        dto.setDeleted(EntityUtils.resolveDeletedSign(servicePayment.getOrderService()
                .getTransportationOrder()
                .isDeleted()));
        dto.setTariffSections(buildTariffSections(servicePayment.getOrderService()));

        //TODO: check field - parentPositionId, paymentCode, bankAccount, correspondentAccount, bic

        return dto;
    }

    private Collection<TariffSectionDto> buildTariffSections(OrderService orderService) {
        return orderService.getTransportationOrder()
                .getRoute()
                .getRouteSections()
                .stream()
                .filter(s ->
                        Objects.equals(s.getTariffSection().getServiceProvider(), orderService.getServiceProvider()))
                .map(s -> new TariffSectionDto(s.getTariffSection().getCode(), s.getOrdinal().toString()))
                .collect(Collectors.toList());
    }

    private BigDecimal getQuantityIn(TransportationOrder transportationOrder) {
        return transportationOrder.getServices()
                .stream()
                .min(Comparator.comparing(OrderService::getProviderSerialNumber)
                        .thenComparing(OrderService::getServiceSerialNumber))
                .map(OrderService::getQuantityIn)
                .orElse(null);
    }

    private BigDecimal getQuantityOut(TransportationOrder transportationOrder) {
        return transportationOrder.getServices()
                .stream()
                .max(Comparator.comparing(OrderService::getProviderSerialNumber)
                        .thenComparing(OrderService::getServiceSerialNumber))
                .map(OrderService::getQuantityOut)
                .orElse(null);
    }
}
