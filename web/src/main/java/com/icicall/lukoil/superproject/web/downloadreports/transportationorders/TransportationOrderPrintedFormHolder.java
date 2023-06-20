package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportationOrderPrintedFormHolder {
    PlanBatchDto planBatch;
    TransportationOrderDto transportationOrder;
    BigDecimal materialQuantityBefore;

    public static TransportationOrderPrintedFormHolder of(PlanBatchDto planBatch,
                                                          TransportationOrderDto lastTransportationOrder) {
        boolean isCorrection = lastTransportationOrder != null;

        BigDecimal materialQuantityBefore = isCorrection
                ? lastTransportationOrder.getQuantity()
                : BigDecimal.ZERO;

        return TransportationOrderPrintedFormHolder.builder()
                .planBatch(planBatch)
                .materialQuantityBefore(materialQuantityBefore)
                .build();
    }
}
