package com.icicall.lukoil.superproject.db.requests;

import com.icicall.lukoil.superproject.application.requests.IntegrationResponseProcessableCheckQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUESTS;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.ERROR;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.SUCCESS;
import static org.jooq.impl.DSL.selectOne;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class IntegrationResponseProcessableCheckQueryImpl<T>
        implements IntegrationResponseProcessableCheckQuery<T> {

    Jooq jooq;

    @Override
    public boolean perform(IntegrationRequest integrationRequest, String answeredEntityId, Instant messageTimestamp) {
        val statusTable = getStatusTable();
        val query = selectOne()
                .from(statusTable)
                .join(INTEGRATION_REQUESTS).on(statusTable.field(getIntegrationRequestId()).eq(INTEGRATION_REQUESTS.ID))
                .where(statusTable.field(getAnsweredEntityId()).eq(answeredEntityId))
                    .and(statusTable.field(getStatusTimestamp())
                            .ge(messageTimestamp.atZone(ZoneId.systemDefault()).toLocalDateTime()))
                    .and(statusTable.field(getStatus()).in(List.of(ERROR.name(), SUCCESS.name())))
                    .and(INTEGRATION_REQUESTS.DATA_FLOW.eq(integrationRequest.getDataFlow().name()))
                    .and(INTEGRATION_REQUESTS.TIMESTAMP.ge(integrationRequest.getTimestamp()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime()));
        return !jooq.create().fetchExists(query);
    }

    protected abstract Table<? extends Record> getStatusTable();

    protected abstract Field<UUID> getIntegrationRequestId();

    protected abstract Field<String> getAnsweredEntityId();

    protected abstract Field<LocalDateTime> getStatusTimestamp();

    protected abstract Field<String> getStatus();
}
