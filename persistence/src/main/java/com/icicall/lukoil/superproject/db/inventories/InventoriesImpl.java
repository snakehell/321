package com.icicall.lukoil.superproject.db.inventories;

import com.icicall.lukoil.superproject.application.inventories.Inventories;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoriesImpl implements Inventories {
    EntityManager entityManager;

    @Override
    public Inventory get(@NonNull UUID id) {
        return entityManager.find(Inventory.class, id);
    }

    @Override
    public InventoryPosition getPosition(@NonNull UUID id) {
        return entityManager.find(InventoryPosition.class, id);
    }

    @Override
    @Transactional
    public Inventory add(Inventory inventory) {
        return entityManager.merge(inventory);
    }

    @Override
    @Transactional
    public InventoryPosition add(InventoryPosition inventoryPosition) {
        return entityManager.merge(inventoryPosition);
    }
}
