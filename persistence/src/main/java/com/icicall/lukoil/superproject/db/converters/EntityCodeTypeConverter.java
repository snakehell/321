package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.domain.main.EntityCodeType;
import org.jooq.impl.EnumConverter;

public class EntityCodeTypeConverter extends EnumConverter<String, EntityCodeType> {
    public EntityCodeTypeConverter() {
        super(String.class, EntityCodeType.class);
    }
}
