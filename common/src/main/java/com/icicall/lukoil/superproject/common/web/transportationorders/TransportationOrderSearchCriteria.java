package com.icicall.lukoil.superproject.common.web.transportationorders;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TransportationOrderSearchCriteria {
    String number;
    Integer planBatchId;
}
