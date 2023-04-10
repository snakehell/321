package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import org.jooq.impl.EnumConverter;

public class OperationConverter extends EnumConverter<String, Operation> {
    public OperationConverter() {
        super(String.class, Operation.class);
    }
}
