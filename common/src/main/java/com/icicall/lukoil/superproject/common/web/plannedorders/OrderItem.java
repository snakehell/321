package com.icicall.lukoil.superproject.common.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils;

import java.math.BigDecimal;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractNotNullField;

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

    // используется для нефтепродуктов
    default BigDecimal getAmountDifference() {
        return getAmount() == null
                ? BigDecimal.ZERO.subtract(getPreviousItemAmount())
                : getAmount().subtract(getPreviousItemAmount());
    }

    // используется для нефтепродуктов
    default BigDecimal getPreviousItemAmount() {
        return extractNotNullField(getPreviousItem(), OrderItem::getAmount, BigDecimal.ZERO);
    }
}
