package com.icicall.lukoil.superproject.common.web.inventories;

import com.icicall.lukoil.superproject.common.web.requests.RequestStatus;
import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.UUID;

@Value
@Builder
public class InventoryIntegrationRequestSearchCriteria {
    UUID inventoryId;
    List<RequestStatus> requestStatuses;
}
