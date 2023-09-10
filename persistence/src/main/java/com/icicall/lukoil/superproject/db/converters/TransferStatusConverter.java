package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import org.jooq.impl.EnumConverter;

public class TransferStatusConverter extends EnumConverter<String, TransferStatus> {
    public TransferStatusConverter() {
        super(String.class, TransferStatus.class);
    }
}
