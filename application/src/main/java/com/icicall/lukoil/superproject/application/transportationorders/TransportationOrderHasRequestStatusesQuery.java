package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderIntegrationRequestSearchCriteria;
import lombok.NonNull;

public interface TransportationOrderHasRequestStatusesQuery {

    boolean perform(@NonNull TransportationOrderIntegrationRequestSearchCriteria searchCriteria);
}
