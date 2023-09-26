package com.icicall.lukoil.superproject.common.web.businessoperations;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.UUID;

@Value
@Builder
public class BusinessOperationSearchCriteria {
    PlanBatchType planBatchType;
    List<UUID> ids;
}
