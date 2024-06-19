package com.icicall.lukoil.superproject.common.web.inspectorpermissions;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.UUID;

@Value
@Builder
public class InspectorPermissionsSearchCriteria {
    UUID permissionsIdExclude;
    LocalDate validityPeriodSince;
    LocalDate validityPeriodTill;
    UUID inspectorId;
    UUID productId;
    UUID producerId;
    UUID portId;
    UUID contractId;
}
