package com.icicall.lukoil.superproject.common.web.routenodes;

import lombok.Builder;
import lombok.Value;

import java.io.Serializable;
import java.util.UUID;

@Value
@Builder
public class RouteNodeDto implements Serializable {
    UUID id;
    String code;
    String name;
    String knote;
    String railwayName;
    boolean active;
}
