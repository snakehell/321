package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import org.jooq.impl.EnumConverter;

public class DataTypeConverter extends EnumConverter<String, DataType> {
    public DataTypeConverter() {
        super(String.class, DataType.class);
    }
}
