package com.icicall.lukoil.superproject.application.userrestrictions;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class UserRestrictionsDocumentParams {
    UUID producerId;
    UUID shipmentConditionId;
    CargoType cargoType;
    UUID departurePointId;
    UUID destinationPointId;
    UUID productId;
}
