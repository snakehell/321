package com.icicall.lukoil.superproject.db.inventories;

import com.icicall.lukoil.superproject.application.inventories.InventoryLinkedTransshipmentActPositionsQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryLinkedTransshipmentActPositionsQueryImpl
        implements InventoryLinkedTransshipmentActPositionsQuery {
    Jooq jooq;

    @Override
    public boolean perform(UUID inventoryId, List<UUID> inventoryPositionIds) {
        Condition condition = TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse();

        if (inventoryId != null) {
            condition = condition.and(INVENTORY_POSITIONS.INVENTORY_ID.eq(inventoryId));
        }

        if (!CollectionUtils.isEmpty(inventoryPositionIds)) {
            condition = condition.and(INVENTORY_POSITIONS.ID.in(inventoryPositionIds));
        }

        val query = selectOne()
                .from(INVENTORY_POSITIONS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID))
                .where(condition);

        return jooq.create()
                .fetchExists(query);
    }
}
