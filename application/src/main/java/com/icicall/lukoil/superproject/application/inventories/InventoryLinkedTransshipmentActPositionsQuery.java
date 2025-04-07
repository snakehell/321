package com.icicall.lukoil.superproject.application.inventories;

import lombok.NonNull;

import java.util.Collection;
import java.util.UUID;

public interface InventoryLinkedTransshipmentActPositionsQuery {
    boolean perform(@NonNull Collection<UUID> inventoryPositionIds);
}
