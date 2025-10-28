package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.LoadingStatus;
import org.jooq.impl.EnumConverter;

public class LoadingStatusConverter extends EnumConverter<String, LoadingStatus> {
    public LoadingStatusConverter() {
        super(String.class, LoadingStatus.class);
    }
}
