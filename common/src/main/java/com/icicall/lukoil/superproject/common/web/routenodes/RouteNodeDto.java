package com.icicall.lukoil.superproject.common.web.routenodes;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.TransportationType;
import lombok.Builder;
import lombok.Value;

import java.io.Serializable;
import java.util.UUID;

@Value
@Builder
public class RouteNodeDto implements Serializable, Identifiable<UUID> {
    UUID id;
    String code;
    String name;
    String englishName;
    String knote;
    String railwayName;
    boolean active;
    TransportationType transportationType;
    CargoType cargoType;
}
