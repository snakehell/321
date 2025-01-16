package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchHasLinkedDocumentsQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.planbatches.LinkedPlanBatchesView.linkedPlanBatches;
import static com.icicall.lukoil.superproject.db.planbatches.LinkedTankerloadPositionsWithTransshipmentActPositionsView.linkedTankerloadPositionsWithTransshipmentActPositions;
import static com.icicall.lukoil.superproject.db.planbatches.LinkedTransshipmentActsView.linkedTransshipmentActs;
import static org.jooq.impl.DSL.exists;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchHasLinkedDocumentsQueryImpl implements PlanBatchHasLinkedDocumentsQuery {

    Jooq jooq;

    @Override
    public boolean perform(@NonNull Integer planBatchId) {
        val linkedTankerloadPositions = linkedTankerloadPositionsWithTransshipmentActPositions(PLAN_BATCHES.ID);
        val linkedTransshipmentActsView = linkedTransshipmentActs(PLAN_BATCHES.ID);
        val linkedPlanBatchesView = linkedPlanBatches(PLAN_BATCHES.ID);

        var query = jooq.create()
                .select()
                .from(PLAN_BATCHES)
                .where(PLAN_BATCHES.ID.eq(planBatchId)
                        .and(exists(linkedTankerloadPositions)
                                .or(exists(linkedTransshipmentActsView))
                                .or(exists(linkedPlanBatchesView))));
        return jooq.create().fetchExists(query);
    }
}
