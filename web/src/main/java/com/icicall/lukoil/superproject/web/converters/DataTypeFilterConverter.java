package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import org.springframework.stereotype.Component;

@Component
public class DataTypeFilterConverter implements WorkplaceFilterConverter<DataType> {

    @Override
    public String convertToRaw(DataType type) {
        return type != null
                ? type.name()
                : null;
    }

    @Override
    public DataType convertToValue(String name) {
        return name != null
                ? DataType.valueOf(name)
                : null;
    }
}
