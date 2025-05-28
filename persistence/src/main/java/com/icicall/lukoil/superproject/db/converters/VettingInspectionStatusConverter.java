package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.riverloads.VettingInspectionStatus;
import org.jooq.impl.EnumConverter;

public class VettingInspectionStatusConverter extends EnumConverter<String, VettingInspectionStatus> {
    public VettingInspectionStatusConverter() {
        super(String.class, VettingInspectionStatus.class);
    }
}
