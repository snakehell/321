package com.icicall.lukoil.superproject.integration.routetelegrams;

import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Comparator;
import java.util.stream.Collectors;

public class ConvertTransportationOrderToRouteTelegramDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<TransportationOrder>, Collection<RouteTelegramDto>> {
    @Override
    public Collection<RouteTelegramDto> convert(
            Collection<TransportationOrder> transportationOrders, ExportResult.Builder exportResult) {
        return transportationOrders.stream()
                .map(t -> {
                    RouteTelegramDto dto = new RouteTelegramDto();

                    dto.setNumber(t.getId().toString());
                    dto.setNumber(t.getRouteTelegramNumber());
                    dto.setDate(t.getRouteTelegramDate());
                    dto.setPaymentAssignmentNumber(t.getPaymentAssignmentNumber());
                    dto.setPaymentAssignmentDate(t.getPaymentAssignmentDate());
                    dto.setPlanBatchNumber(t.getPlanBatch().getId().toString());
                    dto.setMaterialCode(t.getMaterial().getCode());
                    dto.setQuantityIn(getQuantityIn(t));
                    dto.setQuantityOut(getQuantityOut(t));
                    dto.setUomCode(KsssCodeConstants.Uom.TON);

                    if (t.getDeparturePoint() != null) {
                        dto.setDeparturePointCode(t.getDeparturePoint().getCode());
                    }

                    if (t.getDeparturePoint() != null) {
                        dto.setDestinationPointCode(t.getDestinationPoint().getCode());
                    }

                    if (t.getShippingPeriod() != null) {
                        dto.setShippingPeriod(t.getShippingPeriod().atEndOfMonth());
                    }

                    dto.setDeleted(EntityUtils.resolveDeletedSign(t.isDeleted()));
                    dto.setInnerNominationNumber(t.getRouteTelegramExternalCode());

                    //TODO: check fields - quantityOver

                    return dto;
                })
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
