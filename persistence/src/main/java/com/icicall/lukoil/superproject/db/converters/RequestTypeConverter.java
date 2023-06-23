package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.requests.Type;
import org.jooq.impl.EnumConverter;

public class RequestTypeConverter extends EnumConverter<String, Type> {
    public RequestTypeConverter() {
        super(String.class, Type.class);
    }
}
