package com.icicall.lukoil.superproject.web.transportationorders.orderplacements;

import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportationOrderPlacementHolder {
    List<TransportationOrderDto> transportationOrders;
    TransportationOrderPrintedForm printedForm;
}
