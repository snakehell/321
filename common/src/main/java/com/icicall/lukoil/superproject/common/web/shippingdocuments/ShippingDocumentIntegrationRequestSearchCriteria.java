package com.icicall.lukoil.superproject.common.web.shippingdocuments;

import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.requests.RequestStatus;
import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.UUID;

@Value
@Builder
public class ShippingDocumentIntegrationRequestSearchCriteria {
    UUID shippingDocumentId;
    List<RequestStatus> requestStatuses;
    DataFlow dataFlow;
}
