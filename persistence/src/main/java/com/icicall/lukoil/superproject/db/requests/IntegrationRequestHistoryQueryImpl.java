package com.icicall.lukoil.superproject.db.requests;

import com.icicall.lukoil.superproject.application.planbatches.IntegrationRequestHistoryQuery;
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
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUESTS;
import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.RESPONSES;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.select;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IntegrationRequestHistoryQueryImpl implements IntegrationRequestHistoryQuery {
    private static final Field<UUID> REQUEST_ID = field("request_id", UUID.class);
    private static final Field<LocalDateTime> STATUS_TIMESTAMP = field("status_timestamp", LocalDateTime.class);
    private static final Field<String> EXTERNAL_CODE = field("external_code", String.class);
    private static final Field<String> STATUS = field("status", String.class);
    private static final Field<String> MESSAGE = field("message", String.class);

    Jooq jooq;

    @Override
    public List<RequestHistory> perform(@NotBlank String requestEntityId,
                                        @NotNull Collection<String> responseEntityIds) {
        val statusJoin = buildStatusJoin(responseEntityIds).asTable("statuses");
        val query = jooq.create()
                .select(INTEGRATION_REQUESTS.ID,
                        INTEGRATION_REQUESTS.TYPE,
                        INTEGRATION_REQUESTS.TIMESTAMP,
                        INTEGRATION_REQUESTS.USERNAME,
                        INTEGRATION_REQUESTS.SYSTEM_RECEIVER,
                        INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION,
                        statusJoin.field(STATUS_TIMESTAMP),
                        statusJoin.field(STATUS),
                        statusJoin.field(EXTERNAL_CODE),
                        statusJoin.field(MESSAGE))
                .from(INTEGRATION_REQUESTS)
                .join(INTEGRATION_REQUEST_ENTITIES)
                    .on(INTEGRATION_REQUESTS.ID.eq(INTEGRATION_REQUEST_ENTITIES.INTEGRATION_REQUEST_ID))
                .leftJoin(statusJoin).on(INTEGRATION_REQUESTS.ID.eq(statusJoin.field(REQUEST_ID)))
                .where(INTEGRATION_REQUEST_ENTITIES.ENTITY_ID.eq(requestEntityId));

        val requestTypeConverter = new RequestTypeConverter();
        val requestStatusConverter = new RequestStatusConverter();

        return query.fetch(r -> RequestHistory.builder()
                .messageId(r.get(INTEGRATION_REQUESTS.ID))
                .type(r.get(INTEGRATION_REQUESTS.TYPE, requestTypeConverter))
                .timestamp(r.get(INTEGRATION_REQUESTS.TIMESTAMP))
                .username(r.get(INTEGRATION_REQUESTS.USERNAME))
                .systemReceiver(r.get(INTEGRATION_REQUESTS.SYSTEM_RECEIVER))
                .entityIntegrationVersion(r.get(INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION))
                .responseTimestamp(r.get(statusJoin.field(STATUS_TIMESTAMP)))
                .status(r.get(statusJoin.field(STATUS), requestStatusConverter))
                .externalCode(r.get(statusJoin.field(EXTERNAL_CODE)))
                .messages(r.get(statusJoin.field(MESSAGE)))
                .build());
    }

    private Select<? extends Record> buildStatusJoin(@NotNull Collection<String> responseEntityIds) {
        return select(coalesce(INTEGRATION_REQUEST_STATUSES.INTEGRATION_REQUEST_ID, RESPONSES.MESSAGE_ID)
                            .as(REQUEST_ID),
                    coalesce(INTEGRATION_REQUEST_STATUSES.TIMESTAMP, RESPONSES.MESSAGE_TIMESTAMP)
                            .as(STATUS_TIMESTAMP),
                    RESPONSES.EXTERNAL_CODE.as(EXTERNAL_CODE),
                    INTEGRATION_REQUEST_STATUSES.STATUS.as(STATUS),
                    INTEGRATION_REQUEST_STATUSES.MESSAGE.as(MESSAGE))
                .from(INTEGRATION_REQUEST_STATUSES)
                .fullJoin(RESPONSES).on(INTEGRATION_REQUEST_STATUSES.INTEGRATION_REQUEST_ID.eq(RESPONSES.MESSAGE_ID))
                .and(RESPONSES.ENTITY_ID.in(responseEntityIds));
    }
}
