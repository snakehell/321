package com.icicall.lukoil.superproject.db.planbatches;

import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import javax.validation.constraints.NotNull;

import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static org.jooq.impl.DSL.selectOne;

public class LinkedTankerloadPositionsWithTransshipmentActPositionsView {

    public static Select<? extends Record> linkedTankerloadPositionsWithTransshipmentActPositions(
            @NotNull Field<Integer> planBatchId) {
        return selectOne()
                .from(TANKERLOAD_POSITIONS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID.eq(TANKERLOAD_POSITIONS.ID))
                .where(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(planBatchId))
                        .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED);
    }
}
