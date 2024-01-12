package com.icicall.lukoil.superproject.application.inventories;

import com.icicall.lukoil.superproject.common.web.inventories.InventoryIntegrationRequestSearchCriteria;
import lombok.NonNull;

public interface InventoryHasRequestStatusesQuery {
    boolean perform(@NonNull InventoryIntegrationRequestSearchCriteria searchCriteria);
}
