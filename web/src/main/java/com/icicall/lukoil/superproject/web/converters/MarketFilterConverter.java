package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import org.springframework.stereotype.Component;

@Component
public class MarketFilterConverter implements WorkplaceFilterConverter<Market> {

    @Override
    public String convertToRaw(Market market) {
        return market != null
                ? market.name()
                : null;
    }

    @Override
    public Market convertToValue(String name) {
        return name != null
                ? Market.valueOf(name)
                : null;
    }
}
