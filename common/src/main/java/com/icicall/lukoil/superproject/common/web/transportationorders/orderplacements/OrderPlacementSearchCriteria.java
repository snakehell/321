package com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements;

import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType;
import lombok.Builder;
import lombok.Value;

import java.time.YearMonth;

@Value
@Builder
public class OrderPlacementSearchCriteria {
    String username;
    YearMonth shippingPeriod;
    TransportationOrderOperationType operationType;
}
