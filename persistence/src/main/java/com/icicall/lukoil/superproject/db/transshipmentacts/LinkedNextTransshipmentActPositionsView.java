package com.icicall.lukoil.superproject.db.transshipmentacts;

import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import javax.validation.constraints.NotNull;

import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static org.jooq.impl.DSL.select;

public class LinkedNextTransshipmentActPositionsView {

    public static Select<? extends Record> getLinkedNextTransshipmentActPositions(@NotNull Field<UUID> actId) {
        return select()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(actId)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.eq(false)));
    }
}
