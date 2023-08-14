package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import org.jooq.impl.EnumConverter;

public class PlanBatchTypeConverter extends EnumConverter<String, PlanBatchType> {
    public PlanBatchTypeConverter() {
        super(String.class, PlanBatchType.class);
    }
}
