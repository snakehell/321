package com.icicall.lukoil.superproject.db.planbatches;

import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import javax.validation.constraints.NotNull;

import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static org.jooq.impl.DSL.select;

public class LinkedTankerloadPositionWithLoadingInstructionsView {

    public static Select<? extends Record> linkedTankerloadPositionsWithLoadingInstructions(
            @NotNull Field<Integer> planBatchId) {
        return select()
                .from(TANKERLOAD_POSITIONS)
                .where(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(planBatchId)
                        .and(TANKERLOAD_POSITIONS.LOADING_INSTRUCTION_ID.isNotNull()));
    }
}
