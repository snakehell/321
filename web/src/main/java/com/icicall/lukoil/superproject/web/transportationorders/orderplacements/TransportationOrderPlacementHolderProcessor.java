package com.icicall.lukoil.superproject.web.transportationorders.orderplacements;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedFormHolder;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderPlacementHolderProcessor {
    TransportationOrderService transportationOrderService;

    public List<TransportationOrderPrintedFormHolder> buildHolders(List<TransportationOrderDto> placedOrders) {
        return placedOrders
                .stream()
                .map(this::buildHolder)
                .collect(Collectors.toList());
    }

    private TransportationOrderPrintedFormHolder buildHolder(TransportationOrderDto placedOrder) {
        var previousTransportationOrder =
                transportationOrderService.getByChangeNumber(
                        placedOrder.getPlanBatch().getId(),
                        placedOrder.getChangeNumber() - 1);

        return TransportationOrderPrintedFormHolder.of(placedOrder, previousTransportationOrder);
    }
}
