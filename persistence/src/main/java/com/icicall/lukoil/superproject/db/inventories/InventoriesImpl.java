package com.icicall.lukoil.superproject.db.inventories;

import com.icicall.lukoil.superproject.application.inventories.Inventories;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INVENTORIES;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORY_POSITIONS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoriesImpl implements Inventories {
    Jooq jooq;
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

    @Override
    public Optional<Inventory> findInventoryBy(@NonNull String positionId) {
        val query = jooq.create()
                .select(INVENTORIES.asterisk())
                .from(INVENTORIES)
                .join(INVENTORY_POSITIONS).on(INVENTORIES.ID.eq(INVENTORY_POSITIONS.INVENTORY_ID))
                .where(INVENTORY_POSITIONS.ID.cast(String.class).eq(positionId));
        return jooq.fetchOptional(query, Inventory.class);
    }

    @Override
    @Transactional
    public void remove(@NonNull Inventory inventory) {
        entityManager.remove(inventory);
    }
}
