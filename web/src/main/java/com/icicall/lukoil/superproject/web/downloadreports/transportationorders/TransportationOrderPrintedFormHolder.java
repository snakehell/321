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

    //Используется в разрезе корректировки множественных заказов, необходимо по следующей причине:
    // есть 2 ПП с номерами: 1 и 2, формируем множественный заказ, корректируем его, включая ПП 1 и 2 (1 корректировка),
    // корректируем заказ только по ПП с номером 1 (2 корректировка), то при корректировке заказа по ПП с номером 2
    // в поле previousTransportationOrder будет заказ с корректировкой 1,
    // а нам требуется знать заказ с корректировкой 2, который был сделан для ПП с номером 1,
    // но поскольку у заказа с ПП 2 серийные номера разные, то в поле previousTransportationOrder
    // мы не можем отследить заказ для ПП 1.
    final TransportationOrderDto orderWithPreviousChangeNumber;

    final BigDecimal materialQuantityBefore;

    public static TransportationOrderPrintedFormHolder of(TransportationOrderDto placedOrder,
                                                          TransportationOrderDto orderWithPreviousChangeNumber) {
        boolean isCorrection = placedOrder.getPreviousTransportationOrder() != null;

        BigDecimal materialQuantityBefore = isCorrection
                ? placedOrder.getPreviousTransportationOrder().getQuantity()
                : BigDecimal.ZERO;

        return TransportationOrderPrintedFormHolder.builder()
                .transportationOrder(placedOrder)
                .orderWithPreviousChangeNumber(orderWithPreviousChangeNumber)
                .materialQuantityBefore(materialQuantityBefore)
                .build();
    }
}
