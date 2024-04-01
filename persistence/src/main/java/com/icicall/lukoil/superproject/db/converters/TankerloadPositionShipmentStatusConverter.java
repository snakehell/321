package com.icicall.lukoil.superproject.db.converters;

import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionShipmentStatus;
import org.jooq.impl.EnumConverter;

public class TankerloadPositionShipmentStatusConverter extends EnumConverter<String, TankerloadPositionShipmentStatus> {
    public TankerloadPositionShipmentStatusConverter() {
        super(String.class, TankerloadPositionShipmentStatus.class);
    }
}
