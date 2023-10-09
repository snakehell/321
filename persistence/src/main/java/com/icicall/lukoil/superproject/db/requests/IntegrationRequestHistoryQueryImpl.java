package com.icicall.lukoil.superproject.db.requests;

import com.icicall.lukoil.superproject.application.requests.IntegrationRequestHistoryQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.RequestStatusConverter;
import com.icicall.lukoil.superproject.db.converters.RequestTypeConverter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUESTS;
import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class IntegrationRequestHistoryQueryImpl<T> implements IntegrationRequestHistoryQuery<T> {

    Jooq jooq;

    @Override
    public List<RequestHistory> perform(@NotBlank String requestEntityId,
                                        @NotNull Collection<String> responseEntityIds,
                                        @NotNull DataFlow dataFlow) {
        val statusTable = getStatusTable();
        val query = jooq.create()
                .select(INTEGRATION_REQUESTS.ID,
                        INTEGRATION_REQUESTS.TYPE,
                        INTEGRATION_REQUESTS.TIMESTAMP,
                        INTEGRATION_REQUESTS.USERNAME,
                        INTEGRATION_REQUESTS.SYSTEM_RECEIVER,
                        INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION,
                        statusTable.field(getStatusTimestamp()),
                        statusTable.field(getStatus()),
                        statusTable.field(getExternalCode()),
                        statusTable.field(getMessage()))
                .from(statusTable)
                .join(INTEGRATION_REQUESTS).on(statusTable.field(getIntegrationRequestId()).eq(INTEGRATION_REQUESTS.ID))
                .join(INTEGRATION_REQUEST_ENTITIES)
                    .on(INTEGRATION_REQUESTS.ID.eq(INTEGRATION_REQUEST_ENTITIES.INTEGRATION_REQUEST_ID))
                    .and(statusTable.field(getEntityId()).eq(INTEGRATION_REQUEST_ENTITIES.ENTITY_ID))
                .where(statusTable.field(getEntityId()).eq(requestEntityId))
                    .and(statusTable.field(getAnsweredEntityId()).isNull()
                            .or(statusTable.field(getAnsweredEntityId()).in(responseEntityIds)))
                    .and(INTEGRATION_REQUESTS.DATA_FLOW.eq(dataFlow.name()));

        val requestTypeConverter = new RequestTypeConverter();
        val requestStatusConverter = new RequestStatusConverter();

        return query.fetch(r -> RequestHistory.builder()
                .messageId(r.get(INTEGRATION_REQUESTS.ID))
                .type(r.get(INTEGRATION_REQUESTS.TYPE, requestTypeConverter))
                .timestamp(r.get(INTEGRATION_REQUESTS.TIMESTAMP))
                .username(r.get(INTEGRATION_REQUESTS.USERNAME))
                .systemReceiver(r.get(INTEGRATION_REQUESTS.SYSTEM_RECEIVER))
                .entityIntegrationVersion(r.get(INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION))
                .responseTimestamp(r.get(statusTable.field(getStatusTimestamp())))
                .status(r.get(statusTable.field(getStatus()), requestStatusConverter))
                .externalCode(r.get(statusTable.field(getExternalCode())))
                .messages(r.get(statusTable.field(getMessage())))
                .build());
    }

    protected abstract Table<? extends Record> getStatusTable();

    protected abstract Field<UUID> getIntegrationRequestId();

    protected abstract Field<String> getEntityId();

    protected abstract Field<String> getAnsweredEntityId();

    protected abstract Field<LocalDateTime> getStatusTimestamp();

    protected abstract Field<String> getExternalCode();

    protected abstract Field<String> getStatus();

    protected abstract Field<String> getMessage();
}
