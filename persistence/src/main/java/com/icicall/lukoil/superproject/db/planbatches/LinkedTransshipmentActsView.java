package com.icicall.lukoil.superproject.db.planbatches;

import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import javax.validation.constraints.NotNull;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static org.jooq.impl.DSL.selectOne;

public class LinkedTransshipmentActsView {

    public static Select<? extends Record> linkedTransshipmentActs(@NotNull Field<Integer> planBatchId) {
        return selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(planBatchId))
                    .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED);
    }
}
