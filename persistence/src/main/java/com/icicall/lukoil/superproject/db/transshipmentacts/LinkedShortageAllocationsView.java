package com.icicall.lukoil.superproject.db.transshipmentacts;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import javax.validation.constraints.NotNull;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHORTAGE_ALLOCATIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static org.jooq.impl.DSL.select;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class LinkedShortageAllocationsView {

    public static Select<? extends Record> getLinkedShortageAllocations(@NotNull Field<UUID> actId) {
        return select()
                .from(SHORTAGE_ALLOCATIONS)
                .join(INVENTORY_POSITIONS)
                    .on(INVENTORY_POSITIONS.ID.eq(SHORTAGE_ALLOCATIONS.INVENTORY_POSITION_ID))
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ID.eq(SHORTAGE_ALLOCATIONS.TRANSSHIPMENT_ACT_POSITION_ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(actId)
                        .andNot(INVENTORY_POSITIONS.DELETED)
                        .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED));
    }
}
