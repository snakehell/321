package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.enums.SalesMarket;
import org.springframework.stereotype.Component;

@Component
public class SalesMarketFilterConverter implements WorkplaceFilterConverter<SalesMarket> {

    @Override
    public String convertToRaw(SalesMarket market) {
        return market != null
                ? market.name()
                : null;
    }

    @Override
    public SalesMarket convertToValue(String name) {
        return name != null
                ? SalesMarket.valueOf(name)
                : null;
    }
}
