package com.icicall.lukoil.superproject.integration.routetelegrams;

import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Comparator;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConvertTransportationOrderToRouteTelegramDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<TransportationOrder>, Collection<RouteTelegramDto>> {
    TransportHubService transportHubService;

    @Override
    public Collection<RouteTelegramDto> convert(
            Collection<TransportationOrder> transportationOrders, ExportResult.Builder exportResult) {
        return transportationOrders.stream()
                .map(t -> {
                    RouteTelegramDto dto = new RouteTelegramDto();

                    dto.setId(t.getId().toString());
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

                    setDestinationPoint(dto, t);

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

    private void setDestinationPoint(RouteTelegramDto dto, TransportationOrder entity) {
        BusinessOperation businessOperation = entity.getPlanBatch().getBusinessOperation();

        //TODO: try to rewrite as common case
        if (businessOperation.isTransportable()
                && SEA.equals(businessOperation.getShipmentCondition().getCode())) {
            RouteNode departurePortAsDestinationPoint =
                    transportHubService.findTransshipmentUnitFor(entity.getPlanBatch().getDeparturePort(),
                            KsssCodeConstants.ShipmentCondition.PIPE,
                            entity.getPlanBatch().getCargoType())
                        .orElse(entity.getPlanBatch().getDeparturePort());
            dto.setDestinationPointCode(extractField(departurePortAsDestinationPoint, RouteNode::getCode));
        } else {
            dto.setDestinationPointCode(extractField(entity.getDestinationPoint(), RouteNode::getCode));
        }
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
