package com.icicall.lukoil.superproject.common.web.riverloads;

import com.icicall.lukoil.superproject.common.web.enums.ShippingPeriodType;
import lombok.Builder;
import lombok.Singular;
import lombok.Value;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class RiverloadSearchCriteria {
    String username;
    ShippingPeriodType periodType;
    YearMonth month;
    YearMonth since;
    YearMonth till;
    UUID portId;
    List<VettingInspectionStatus> vettingInspectionStatuses;
    UUID mtrNodeId;
    boolean showDeleted;
    List<String> berths;
    @Singular(ignoreNullCollections = true)
    Collection<Integer> tankerIds;
    UUID shipmentConditionId;
    LocalDate shippingDate;
    UUID riverloadId;
}
