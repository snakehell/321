package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.requests.IntegrationResponseProcessableCheckQueryImpl;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCH_INTEGRATION_REQUEST_STATUSES;

@Repository
@Transactional(readOnly = true)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchIntegrationResponseProcessableCheckQueryImpl
        extends IntegrationResponseProcessableCheckQueryImpl<PlanBatch> {

    public PlanBatchIntegrationResponseProcessableCheckQueryImpl(Jooq jooq) {
        super(jooq);
    }

    @Override
    protected Table<? extends Record> getStatusTable() {
        return PLAN_BATCH_INTEGRATION_REQUEST_STATUSES;
    }

    @Override
    protected Field<UUID> getIntegrationRequestId() {
        return PLAN_BATCH_INTEGRATION_REQUEST_STATUSES.INTEGRATION_REQUEST_ID;
    }

    @Override
    protected Field<String> getAnsweredEntityId() {
        return PLAN_BATCH_INTEGRATION_REQUEST_STATUSES.ANSWERED_ENTITY_ID;
    }

    @Override
    protected Field<LocalDateTime> getStatusTimestamp() {
        return PLAN_BATCH_INTEGRATION_REQUEST_STATUSES.ANSWERED_TIMESTAMP;
    }

    @Override
    protected Field<String> getStatus() {
        return PLAN_BATCH_INTEGRATION_REQUEST_STATUSES.STATUS;
    }
}
