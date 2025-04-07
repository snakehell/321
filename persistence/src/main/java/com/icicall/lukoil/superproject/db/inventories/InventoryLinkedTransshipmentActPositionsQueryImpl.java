package com.icicall.lukoil.superproject.db.inventories;

import com.icicall.lukoil.superproject.application.inventories.InventoryLinkedTransshipmentActPositionsQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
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

    /**
     * Метод предоставляет возможность проверить наличие связки позиций актов перевалки с позициями акта инвентаризации.
     * @param inventoryPositionIds ID позиций акта инвентаризации, помеченных на удаление
     * @return true, если хотя бы одна позиция акта перевалки связана с позицией акта инвентаризации, иначе false
     */
    @Override
    public boolean perform(@NonNull Collection<UUID> inventoryPositionIds) {
        val query = selectOne()
                .from(INVENTORY_POSITIONS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID))
                .where(INVENTORY_POSITIONS.ID.in(inventoryPositionIds)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()));

        return jooq.create()
                .fetchExists(query);
    }
}
