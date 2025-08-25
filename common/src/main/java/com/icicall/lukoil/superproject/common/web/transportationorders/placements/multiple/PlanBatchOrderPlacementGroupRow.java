package com.icicall.lukoil.superproject.common.web.transportationorders.placements.multiple;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PlanBatchOrderPlacementGroupRow {
    @EqualsAndHashCode.Include
    private final String consignor;
    @EqualsAndHashCode.Include
    private final String tariffPayer;
    @EqualsAndHashCode.Include
    private final boolean headLossCalculated;
    @EqualsAndHashCode.Include
    private final Integer transportationOrderOutgoingNumber;

    @Setter
    private boolean checkedGroup;

    public PlanBatchOrderPlacementGroupRow(String consignor,
                                           String tariffPayer,
                                           boolean headLossCalculated,
                                           Integer transportationOrderOutgoingNumber) {
        this.consignor = consignor;
        this.tariffPayer = tariffPayer;
        this.headLossCalculated = headLossCalculated;
        this.transportationOrderOutgoingNumber = transportationOrderOutgoingNumber;
    }
}
