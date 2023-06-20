package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.requests.RequestStatus;
import org.jooq.impl.EnumConverter;

public class RequestStatusConverter extends EnumConverter<String, RequestStatus> {
    public RequestStatusConverter() {
        super(String.class, RequestStatus.class);
    }
}
