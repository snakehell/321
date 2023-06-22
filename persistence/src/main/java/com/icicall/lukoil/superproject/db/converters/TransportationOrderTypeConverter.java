package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;
import org.jooq.impl.EnumConverter;

public class TransportationOrderTypeConverter extends EnumConverter<String, TransportationOrderType> {
    public TransportationOrderTypeConverter() {
        super(String.class, TransportationOrderType.class);
    }
}
