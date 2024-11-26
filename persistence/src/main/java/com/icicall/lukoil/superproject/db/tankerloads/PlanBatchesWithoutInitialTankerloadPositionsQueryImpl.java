package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.PlanBatchesWithoutInitialTankerloadPositionsQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchesWithoutInitialTankerloadPositionsQueryImpl
        implements PlanBatchesWithoutInitialTankerloadPositionsQuery {

    Jooq jooq;

    @Override
    public Collection<Integer> perform(@NonNull Collection<Integer> planBatchIds) {
        return jooq.create()
                .select(PLAN_BATCHES.ID)
                .from(PLAN_BATCHES)
                .where(PLAN_BATCHES.ID.in(planBatchIds)
                        .and(notExists(selectOne()
                                .from(TANKERLOAD_POSITIONS)
                                .where(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID)
                                        .and(TANKERLOAD_POSITIONS.INITIAL.isTrue())))))
                .fetch(r -> r.get(PLAN_BATCHES.ID));
    }
}
