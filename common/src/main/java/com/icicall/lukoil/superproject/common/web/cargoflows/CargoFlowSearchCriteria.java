package com.icicall.lukoil.superproject.common.web.cargoflows;

import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.Builder;
import lombok.Singular;
import lombok.Value;

import java.util.List;
import java.util.UUID;

@Value
@Builder
public class CargoFlowSearchCriteria {
    UUID producerId;
    RouteNodeDto departurePoint;
    RouteNodeDto destinationPoint;
    UUID salesPlaceId;
    CargoType cargoType;
    Market market;
    String producerNameTemplate;
    String departurePointNameTemplate;
    String destinationPointNameTemplate;
    String salesPlaceNameTemplate;
    @Singular(ignoreNullCollections = true)
    List<BusinessOperationDto> businessOperations;
    Boolean active;
    Boolean transportable;
    String username;
    boolean restricted;
}
