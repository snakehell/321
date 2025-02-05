package com.icicall.lukoil.superproject.db.planbatches;

import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import javax.validation.constraints.NotNull;

import static com.icicall.lukoil.superproject.db.Tables.RELATED_PLAN_BATCHES;
import static org.jooq.impl.DSL.select;

public class LinkedPlanBatchesView {

    public static Select<? extends Record> linkedPlanBatches(@NotNull Field<Integer> planBatchId) {
        return select()
                .from(RELATED_PLAN_BATCHES)
                .where(RELATED_PLAN_BATCHES.PLAN_BATCH_CHILD_ID.eq(planBatchId))
                .union(select()
                        .from(RELATED_PLAN_BATCHES)
                        .where(RELATED_PLAN_BATCHES.PLAN_BATCH_PARENT_ID.eq(planBatchId))
                );
    }
}
