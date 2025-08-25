package com.icicall.lukoil.superproject.common.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.Builder;
import lombok.Value;

import java.time.YearMonth;
import java.util.UUID;

@Value
@Builder
public class PlannedOrdersSearchCriteria {
    YearMonth period;
    PlanningPeriodType type;
    Integer version;
    CargoType cargoType;
    UUID idToExclude;
    UUID id;
    String username;
    boolean readOnly;
}
