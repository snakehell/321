package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.enums.Market;
import org.jooq.impl.EnumConverter;

public class MarketConverter extends EnumConverter<String, Market> {

    public MarketConverter() {
        super(String.class, Market.class);
    }
}
