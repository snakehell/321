package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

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
    final TransportationOrderDto transportationOrder;
    final BigDecimal materialQuantityBefore;

    public static TransportationOrderPrintedFormHolder of(TransportationOrderDto placedOrder) {
        boolean isCorrection = placedOrder.getPreviousTransportationOrder() != null;

        BigDecimal materialQuantityBefore = isCorrection
                ? placedOrder.getPreviousTransportationOrder().getQuantity()
                : BigDecimal.ZERO;

        return TransportationOrderPrintedFormHolder.builder()
                .transportationOrder(placedOrder)
                .materialQuantityBefore(materialQuantityBefore)
                .build();
    }
}
