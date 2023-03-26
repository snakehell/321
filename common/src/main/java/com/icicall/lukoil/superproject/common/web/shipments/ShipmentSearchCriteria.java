package com.icicall.lukoil.superproject.common.web.shipments;

import lombok.Builder;
import lombok.Value;

import java.util.Collection;
import java.util.UUID;

@Value
@Builder
public class ShipmentSearchCriteria {
    String code;
    Collection<UUID> ids;
}
