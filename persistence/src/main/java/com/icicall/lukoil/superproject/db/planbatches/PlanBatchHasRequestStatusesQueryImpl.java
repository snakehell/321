package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchHasRequestStatusesQuery;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchIntegrationRequestSearchCriteria;
import com.icicall.lukoil.superproject.common.web.requests.RequestStatus;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.requests.DataFlow;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUESTS;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCH_INTEGRATION_REQUEST_STATUSES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchHasRequestStatusesQueryImpl implements PlanBatchHasRequestStatusesQuery {

    Jooq jooq;

    @Override
    public boolean perform(@NonNull PlanBatchIntegrationRequestSearchCriteria searchCriteria) {
        var query = jooq.create()
                .select()
                .from(PLAN_BATCH_INTEGRATION_REQUEST_STATUSES)
                .join(INTEGRATION_REQUESTS)
                    .on(INTEGRATION_REQUESTS.ID.eq(PLAN_BATCH_INTEGRATION_REQUEST_STATUSES.INTEGRATION_REQUEST_ID))
                .where(buildCondition(searchCriteria));
        return jooq.create().fetchExists(query);
    }

    private Condition buildCondition(@NonNull PlanBatchIntegrationRequestSearchCriteria searchCriteria) {
        Condition condition = INTEGRATION_REQUESTS.DATA_FLOW.eq(DataFlow.PLAN_BATCHES.name());

        if (searchCriteria.getPlanBatchId() != null) {
            condition = condition.and(PLAN_BATCH_INTEGRATION_REQUEST_STATUSES.ENTITY_ID
                    .eq(searchCriteria.getPlanBatchId().toString()));
        }

        List<RequestStatus> requestStatuses = searchCriteria.getRequestStatuses();
        if (!requestStatuses.isEmpty()) {
            condition = condition.and(PLAN_BATCH_INTEGRATION_REQUEST_STATUSES.STATUS.in(requestStatuses));
        }

        return condition;
    }
}
