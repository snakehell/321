package com.icicall.lukoil.superproject.common.web.plannedorders;

import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class CargoFlowsForDestinationPointsMatchingParam {
    UUID producerId;
    UUID departurePointId;
    UUID salesPlaceId;
}
