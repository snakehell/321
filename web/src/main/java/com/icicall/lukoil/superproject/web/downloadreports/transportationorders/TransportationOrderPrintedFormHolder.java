package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportationOrderPrintedFormHolder {
    final PlanBatchDto planBatch;
    final TransportationOrderDto transportationOrder;
    final BigDecimal materialQuantityBefore;

    public static TransportationOrderPrintedFormHolder of(TransportationOrderDto placedOrder,
                                                          TransportationOrderDto lastTransportationOrder) {
        boolean isCorrection = lastTransportationOrder != null;

        BigDecimal materialQuantityBefore = isCorrection
                ? lastTransportationOrder.getQuantity()
                : BigDecimal.ZERO;

        return TransportationOrderPrintedFormHolder.builder()
                .planBatch(placedOrder.getPlanBatch())
                .transportationOrder(placedOrder)
                .materialQuantityBefore(materialQuantityBefore)
                .build();
    }
}
