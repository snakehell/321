package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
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
    CargoType cargoType;
    BigDecimal materialQuantityBefore;

    public static TransportationOrderPrintedFormHolder of(PlanBatchDto planBatch) {
        boolean isCorrection = planBatch.getTransportationOrder() != null;

        return TransportationOrderPrintedFormHolder.builder()
                .planBatch(planBatch)
                .cargoType(planBatch.getCargoType())
                .materialQuantityBefore(isCorrection
                        ? planBatch.getTransportationOrder().getQuantity()
                        : BigDecimal.ZERO)
                .build();
    }
}
