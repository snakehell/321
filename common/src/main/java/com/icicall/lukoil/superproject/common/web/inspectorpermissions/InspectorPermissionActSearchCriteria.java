package com.icicall.lukoil.superproject.common.web.inspectorpermissions;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class InspectorPermissionActSearchCriteria {
    UUID portId;
    LocalDate date;
    UUID productId;
    CargoType cargoType;
    List<UUID> producersId;
    List<UUID> shipmentsId;
    String userCompanyId;
}
