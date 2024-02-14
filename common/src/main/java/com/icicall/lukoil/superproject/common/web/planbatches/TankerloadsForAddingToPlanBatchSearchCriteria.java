package com.icicall.lukoil.superproject.common.web.planbatches;

import lombok.Value;

import java.util.List;
import java.util.UUID;

@Value
public class TankerloadsForAddingToPlanBatchSearchCriteria {
    PlanBatchDto planBatch;
    List<UUID> possibleTankerloadPortIds;
}
