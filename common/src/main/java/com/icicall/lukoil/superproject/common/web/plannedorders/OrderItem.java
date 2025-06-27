package com.icicall.lukoil.superproject.common.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils;

import java.math.BigDecimal;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

public interface OrderItem {
    BigDecimal getAmount();

    SalesPlaceDirection getDirection();

    OrderItem getPreviousItem();

    SalesPlaceDto getSalesPlace();

    default boolean isChanged() {
        return (getPreviousItem() != null && getDirection() != getPreviousItem().getDirection())
                || !BigDecimalUtils.isEqual(getAmount(),
                    extractField(getPreviousItem(), OrderItem::getAmount),
                    true);
    }
}
