package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.enums.SalesMarket;
import org.jooq.impl.EnumConverter;

public class SalesMarketConverter extends EnumConverter<String, SalesMarket> {
    public SalesMarketConverter() {
        super(String.class, SalesMarket.class);
    }
}
