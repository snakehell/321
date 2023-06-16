package com.icicall.lukoil.superproject.common.web.routes;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RouteSearchCriteria {
    CargoType cargoType;
    String template;
    Boolean active;
    String username;
}
