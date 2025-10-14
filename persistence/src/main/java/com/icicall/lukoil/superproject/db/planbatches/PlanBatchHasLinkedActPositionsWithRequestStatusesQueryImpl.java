package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchHasLinkedActPositionsWithRequestStatusesQuery;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchIntegrationRequestSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.requests.DataFlow;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUESTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static org.jooq.impl.DSL.cast;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchHasLinkedActPositionsWithRequestStatusesQueryImpl
        implements PlanBatchHasLinkedActPositionsWithRequestStatusesQuery {

    Jooq jooq;

    @Override
    public boolean perform(@NonNull PlanBatchIntegrationRequestSearchCriteria searchCriteria) {
        var query = jooq.create()
                .selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES)
                    .on(cast(TRANSSHIPMENT_ACTS.ID, String.class)
                            .eq(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.ENTITY_ID))
                .join(INTEGRATION_REQUESTS)
                    .on(INTEGRATION_REQUESTS.ID
                            .eq(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.INTEGRATION_REQUEST_ID))
                .where(buildCondition(searchCriteria));
        return jooq.create().fetchExists(query);
    }

    private Condition buildCondition(@NonNull PlanBatchIntegrationRequestSearchCriteria searchCriteria) {
        Condition condition = INTEGRATION_REQUESTS.DATA_FLOW.eq(DataFlow.ACTS.name())
                .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED);

        if (searchCriteria.getPlanBatchId() != null) {
            condition = condition.and(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(searchCriteria.getPlanBatchId()));
        }

        if (CollectionUtils.isEmpty(searchCriteria.getRequestStatuses())) {
            condition = condition
                    .and(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.STATUS.in(searchCriteria.getRequestStatuses()));
        }

        return condition;
    }
}
