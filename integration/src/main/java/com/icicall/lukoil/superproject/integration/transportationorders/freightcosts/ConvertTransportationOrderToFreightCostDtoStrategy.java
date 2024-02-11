package com.icicall.lukoil.superproject.integration.transportationorders.freightcosts;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderFieldMapper;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.domain.main.transportationorders.ServicePayment;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConvertTransportationOrderToFreightCostDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<TransportationOrder>, Collection<FreightCostDto>> {
    TransportationOrderFieldMapper fieldMapper;

    @Override
    public Collection<FreightCostDto> convert(
            Collection<TransportationOrder> transportationOrders, ExportResult.Builder exportResult) {
        return transportationOrders.stream()
                .map(this::buildFreightCost)
                .collect(Collectors.toList());
    }

    private FreightCostDto buildFreightCost(TransportationOrder transportationOrder) {
        BigDecimal completionRate = transportationOrder.getClosureQuantity()
                .divide(fieldMapper.defineQuantityOut(transportationOrder).get(), 100, RoundingMode.HALF_UP);

        FreightCostDto freightCost = new FreightCostDto();

        freightCost.setPlanBatchCode(transportationOrder.getPlanBatch().getId().toString());
        freightCost.setPaymentAssignmentNumber(transportationOrder.getPaymentAssignmentNumber());
        freightCost.setPaymentAssignmentDate(transportationOrder.getPaymentAssignmentDate());
        freightCost.setMaterialCode(transportationOrder.getMaterial().getCode());
        freightCost.setQuantityOut(fieldMapper.defineQuantityOut(transportationOrder).get()
                .multiply(completionRate)
                .setScale(3, RoundingMode.HALF_UP));
        freightCost.setQuantityIn(fieldMapper.defineQuantityIn(transportationOrder).get()
                .multiply(completionRate)
                .setScale(3, RoundingMode.HALF_UP));
        freightCost.setUomCode(KsssCodeConstants.Uom.TON);
        freightCost.setPositions(buildPositions(transportationOrder, completionRate));

        return freightCost;
    }

    private Collection<FreightCostPositionDto> buildPositions(TransportationOrder transportationOrder,
                                                              BigDecimal completionRate) {

        return transportationOrder.getServices()
                .stream()
                .flatMap(i -> i.getPayments().stream())
                .filter(i -> Objects.requireNonNullElse(i.getPaymentSum(), BigDecimal.ZERO).signum() != 0)
                .map(i -> buildPosition(i, completionRate))
                .collect(Collectors.toList());
    }

    private FreightCostPositionDto buildPosition(ServicePayment servicePayment, BigDecimal completionRate) {
        FreightCostPositionDto position = new FreightCostPositionDto();

        position.setPaymentAssignmentId(servicePayment.getId().toString());
        position.setQuantityIn(servicePayment.getQuantityIn()
                .multiply(completionRate)
                .setScale(3, RoundingMode.HALF_UP));
        position.setQuantityOut(servicePayment.getQuantityOut()
                .multiply(completionRate)
                .setScale(3, RoundingMode.HALF_UP));
        position.setTariff(calcTariff(servicePayment));
        position.setPaymentSum(servicePayment.getPaymentSum());
        position.setVat(servicePayment.getTaxSum());
        if (servicePayment.getTaxRate() != null) {
            position.setVatRate(servicePayment.getTaxRate().intValue());
        }
        boolean deletedTransportationOrder = servicePayment.getOrderService()
                .getTransportationOrder()
                .isDeleted();

        position.setDeleted(EntityUtils.resolveDeletedSign(servicePayment.isDeleted() || deletedTransportationOrder));

        return position;
    }

    private BigDecimal calcTariff(ServicePayment servicePayment) {
        if (servicePayment.getPaymentSum() == null) {
            return null;
        }
        return servicePayment.getPaymentSum()
                .divide(servicePayment.getQuantityIn(), 2, RoundingMode.HALF_UP);
    }
}
