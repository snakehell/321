package com.icicall.lukoil.superproject.application.inventories;

import java.util.List;
import java.util.UUID;

public interface InventoryLinkedTransshipmentActPositionsQuery {
    boolean perform(UUID inventoryId, List<UUID> inventoryPositionIds);
}
