package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.enums.ShippingPeriodType;
import org.springframework.stereotype.Component;

@Component
public class ShippingPeriodTypeFilterConverter implements WorkplaceFilterConverter<ShippingPeriodType> {

    @Override
    public String convertToRaw(ShippingPeriodType type) {
        return type != null
                ? type.name()
                : null;
    }

    @Override
    public ShippingPeriodType convertToValue(String name) {
        return name != null
                ? ShippingPeriodType.valueOf(name)
                : null;
    }
}
