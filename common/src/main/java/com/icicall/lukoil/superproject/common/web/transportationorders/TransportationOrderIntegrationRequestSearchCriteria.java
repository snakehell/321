package com.icicall.lukoil.superproject.common.web.transportationorders;

import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.requests.RequestStatus;
import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.UUID;

@Value
@Builder
public class TransportationOrderIntegrationRequestSearchCriteria {
    UUID transportationOrderId;
    List<RequestStatus> requestStatuses;
    DataFlow dataFlow;
}
