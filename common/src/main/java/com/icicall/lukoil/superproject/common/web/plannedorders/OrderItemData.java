package com.icicall.lukoil.superproject.common.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class OrderItemData implements OrderItem {
    BigDecimal amount;
    SalesPlaceDirection direction;
    OrderItem previousItem;
    SalesPlaceDto salesPlace;
}
