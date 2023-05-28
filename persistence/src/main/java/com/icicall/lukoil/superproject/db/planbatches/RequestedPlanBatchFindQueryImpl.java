package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RequestedPlanBatchFindQueryImpl implements RequestedEntitiesFindQuery<PlanBatch> {
    Jooq jooq;

    @Override
    public Collection<PlanBatch> perform(UUID integrationRequestId) {
        val query = jooq.create()
                .select(PLAN_BATCHES.asterisk())
                .from(PLAN_BATCHES)
                .join(INTEGRATION_REQUEST_ENTITIES)
                    .on(INTEGRATION_REQUEST_ENTITIES.ENTITY_ID.eq(PLAN_BATCHES.ID.cast(String.class)))
                    .and(INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION
                            .eq(PLAN_BATCHES.APPROVAL_STATUS_TIMESTAMP))
                .where(INTEGRATION_REQUEST_ENTITIES.INTEGRATION_REQUEST_ID.eq(integrationRequestId));
        return jooq.fetch(query, PlanBatch.class);
    }
}
