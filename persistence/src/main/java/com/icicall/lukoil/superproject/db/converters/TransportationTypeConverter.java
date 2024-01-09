package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.enums.TransportationType;
import org.jooq.impl.EnumConverter;

public class TransportationTypeConverter extends EnumConverter<String, TransportationType> {
    public TransportationTypeConverter() {
        super(String.class, TransportationType.class);
    }
}
