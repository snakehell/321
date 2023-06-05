package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import org.jooq.impl.EnumConverter;

public class ApprovalStatusConverter extends EnumConverter<String, ApprovalStatus> {
    public ApprovalStatusConverter() {
        super(String.class, ApprovalStatus.class);
    }
}
