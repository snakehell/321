package com.icicall.lukoil.superproject.application.inventories;

import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition;
import lombok.NonNull;

import java.util.Optional;
import java.util.UUID;

public interface Inventories {

    Inventory get(@NonNull UUID id);

    InventoryPosition getPosition(@NonNull UUID id);

    Inventory add(Inventory inventory);

    InventoryPosition add(InventoryPosition inventoryPosition);

    Optional<Inventory> findInventoryBy(@NonNull String positionId);

    void remove(@NonNull Inventory inventory);
}
