package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.transshipmentacts.Operation;
import org.jooq.impl.EnumConverter;

public class OperationConverter extends EnumConverter<String, Operation> {
    public OperationConverter() {
        super(String.class, Operation.class);
    }
}
