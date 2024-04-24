package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationType;
import org.jooq.impl.EnumConverter;

public class TransshipmentActDeviationTypeConverter extends EnumConverter<String, TransshipmentActDeviationType> {
    public TransshipmentActDeviationTypeConverter() {
        super(String.class, TransshipmentActDeviationType.class);
    }
}
