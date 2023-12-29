package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchRelatedParentFindQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.RELATED_PLAN_BATCHES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchRelatedParentFindQueryImpl implements PlanBatchRelatedParentFindQuery {
    Jooq jooq;

    @Override
    public List<PlanBatch> perform(@NonNull Integer id) {
        val query = jooq.create()
                .select(PLAN_BATCHES.asterisk())
                .from(PLAN_BATCHES)
                .join(RELATED_PLAN_BATCHES)
                    .on(RELATED_PLAN_BATCHES.PLAN_BATCH_PARENT_ID.eq(PLAN_BATCHES.ID))
                .where(RELATED_PLAN_BATCHES.PLAN_BATCH_CHILD_ID.eq(id));

        return jooq.fetch(query, PlanBatch.class);
    }
}
