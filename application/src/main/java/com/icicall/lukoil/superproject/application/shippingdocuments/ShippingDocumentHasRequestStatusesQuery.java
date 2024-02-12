package com.icicall.lukoil.superproject.application.shippingdocuments;

import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentIntegrationRequestSearchCriteria;
import lombok.NonNull;

public interface ShippingDocumentHasRequestStatusesQuery {

    boolean perform(@NonNull ShippingDocumentIntegrationRequestSearchCriteria searchCriteria);
}
