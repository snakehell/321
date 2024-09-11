package com.icicall.lukoil.superproject.db.transshipmentacts;

import lombok.val;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import javax.validation.constraints.NotNull;

import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;

public class LinkedNextTransshipmentActPositionsView {

    public static Select<? extends Record> getLinkedNextTransshipmentActPositions(@NotNull Field<UUID> actId) {
        return select()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(actId)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.eq(false)));
    }

    public static Select<? extends Record> buildActInPreviousActNumber(Field<UUID> actId) {
        val acts =  TRANSSHIPMENT_ACTS.as("acts");

        return selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(acts)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(acts.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(acts.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .where(actId.eq(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID))
                .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse())
                .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse());
    }
}
