package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import org.springframework.stereotype.Component;

@Component
public class ReportDataTypeFilterConverter implements WorkplaceFilterConverter<ReportDataType> {

    @Override
    public String convertToRaw(ReportDataType type) {
        return type != null
                ? type.name()
                : null;
    }

    @Override
    public ReportDataType convertToValue(String name) {
        return name != null
                ? ReportDataType.valueOf(name)
                : null;
    }
}
