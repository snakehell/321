package com.icicall.lukoil.superproject.common.web.transporthubs;

import lombok.Value;

import java.util.UUID;

@Value
public class TransportHubsSearchCriteria {
    UUID routeNodeId;
    Boolean active;
}
