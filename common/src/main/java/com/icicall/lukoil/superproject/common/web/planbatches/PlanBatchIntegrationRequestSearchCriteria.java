package com.icicall.lukoil.superproject.common.web.planbatches;

import com.icicall.lukoil.superproject.common.web.requests.RequestStatus;
import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class PlanBatchIntegrationRequestSearchCriteria {
    Integer planBatchId;
    List<RequestStatus> requestStatuses;
}
