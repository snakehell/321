package com.icicall.lukoil.superproject.db.inventories;

import com.icicall.lukoil.superproject.application.inventories.Inventories;
import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.DocumentInfoImpl;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDataDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.persistence.EntityManager;
import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INVENTORIES;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHORTAGE_ALLOCATIONS;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;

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
    public List<Inventory> getInventories(InventorySearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(INVENTORIES)
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, Inventory.class);
    }

    @Override
    public List<DocumentInfo> getDocumentInfo(@NotNull InventorySearchCriteria searchCriteria) {
        return jooq.create()
                .select(INVENTORIES.ID, INVENTORIES.NUMBER, INVENTORIES.DATE)
                .from(INVENTORIES)
                .where(buildCondition(searchCriteria))
                .fetch(r -> new DocumentInfoImpl(r.get(INVENTORIES.NUMBER), r.get(INVENTORIES.DATE)));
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

    private Condition buildCondition(@NonNull InventorySearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (!CollectionUtils.isEmpty(searchCriteria.getPositionIds())) {
            condition = condition.and(INVENTORIES.ID.in(
                    select(INVENTORY_POSITIONS.INVENTORY_ID)
                            .from(INVENTORY_POSITIONS)
                            .where(INVENTORY_POSITIONS.ID.in(searchCriteria.getPositionIds()))));
        }

        if (searchCriteria.getApprovalStatus() != null) {
            condition = condition.and(INVENTORIES.APPROVAL_STATUS
                    .eq(searchCriteria.getApprovalStatus().name()));
        }

        if (searchCriteria.getDateAfter() != null) {
            condition = condition.and(INVENTORIES.DATE.gt(searchCriteria.getDateAfter()));
        }

        if (searchCriteria.getDateBefore() != null) {
            condition = condition.and(INVENTORIES.DATE.lt(searchCriteria.getDateBefore()));
        }

        if (searchCriteria.getPreviousActPositionIds() != null) {
            condition = condition.and(INVENTORIES.ID.in(
                    select(INVENTORY_POSITIONS.INVENTORY_ID)
                            .from(INVENTORY_POSITIONS)
                            .join(SHORTAGE_ALLOCATIONS)
                                .on(SHORTAGE_ALLOCATIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID))
                            .where(SHORTAGE_ALLOCATIONS.TRANSSHIPMENT_ACT_POSITION_ID.in(
                                    searchCriteria.getPreviousActPositionIds())
                                    .andNot(INVENTORY_POSITIONS.DELETED))));
        }

        return condition;
    }

    @Override
    public Collection<InventoryPositionDataDto> getDeletedInventoryPositions(@NonNull Collection<UUID> ids) {
        var query = jooq.create()
                .select(INVENTORIES.NUMBER,
                        INVENTORIES.DATE,
                        INVENTORY_POSITIONS.NUMBER)
                .from(INVENTORY_POSITIONS)
                .join(INVENTORIES)
                    .on(INVENTORY_POSITIONS.INVENTORY_ID.eq(INVENTORIES.ID))
                .where(INVENTORY_POSITIONS.ID.in(ids)
                        .and(INVENTORY_POSITIONS.DELETED.isTrue()));

        return query.fetch(r -> InventoryPositionDataDto.builder()
                .inventoryNumber(r.get(INVENTORIES.NUMBER))
                .inventoryDate(r.get(INVENTORIES.DATE))
                .positionNumber(r.get(INVENTORY_POSITIONS.NUMBER))
                .build());
    }
}
