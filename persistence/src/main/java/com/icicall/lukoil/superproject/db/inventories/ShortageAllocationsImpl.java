package com.icicall.lukoil.superproject.db.inventories;

import com.icicall.lukoil.superproject.application.inventories.ShortageAllocations;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.inventories.ShortageAllocation;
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
import static com.icicall.lukoil.superproject.db.Tables.SHORTAGE_ALLOCATIONS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShortageAllocationsImpl implements ShortageAllocations {

    Jooq jooq;

    @Override
    public Collection<ShortageAllocation> getAllocationsByTransshipmentActPositionIds(
            @NonNull Collection<UUID> positionIds) {

        val query = jooq.create()
                .select(SHORTAGE_ALLOCATIONS.asterisk())
                .from(SHORTAGE_ALLOCATIONS)
                .join(INVENTORY_POSITIONS)
                    .on(INVENTORY_POSITIONS.ID.eq(SHORTAGE_ALLOCATIONS.INVENTORY_POSITION_ID))
                .where(SHORTAGE_ALLOCATIONS.TRANSSHIPMENT_ACT_POSITION_ID.in(positionIds)
                        .and(INVENTORY_POSITIONS.DELETED.isFalse()));

        return jooq.fetch(query, ShortageAllocation.class);
    }
}
