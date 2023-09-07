package com.icicall.lukoil.superproject.web.transportationorders.orderplacements;

import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderPlacementHolder {
    List<TransportationOrderDto> transportationOrders;
    TransportationOrderPrintedForm printedForm;
    boolean draft;
}
