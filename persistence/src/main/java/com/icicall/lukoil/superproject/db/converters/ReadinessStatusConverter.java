package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import org.jooq.impl.EnumConverter;

public class ReadinessStatusConverter extends EnumConverter<String, ReadinessStatus> {
    public ReadinessStatusConverter() {
        super(String.class, ReadinessStatus.class);
    }
}
