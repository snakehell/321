package com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements;

import lombok.Value;

@Value
public class PlanBatchOrderPlacementGroupRow {
    String consignor;
    String tariffPayer;
    boolean headLossCalculated;
    Integer transportationOrderChangeVersion;
}
