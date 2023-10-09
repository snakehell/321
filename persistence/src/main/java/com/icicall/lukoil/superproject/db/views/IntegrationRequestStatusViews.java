package com.icicall.lukoil.superproject.db.views;

import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.Table;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUESTS;
import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.ERROR;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.FAILED_TRANSFER;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.NOT_VALID_TO_TRANSFER;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.POSTED;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.SENT;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.SKIPPED_TRANSFER;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.SUCCESS;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.UNKNOWN;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.val;
import static org.jooq.impl.DSL.when;

public class IntegrationRequestStatusViews {
    public static final Field<String> STATUS = field("STATUS", String.class);
    public static final Field<LocalDateTime> INTEGRATION_VERSION = field("integrationVersion", LocalDateTime.class);
    private static final Field<UUID> INTEGRATION_REQUEST_ID = field("INTEGRATION_REQUEST_ID", UUID.class);
    private static final Field<LocalDateTime> TIMESTAMP = field("TIMESTAMP", LocalDateTime.class);

    /**
     * Подзапрос, выдающий статус запроса на интеграцию для сущности.
     * Статус вида {@link com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus}
     */
    public static Select<? extends Record> buildCurrentRequestStatus(
            Field<String> entityIdField, Table<? extends Record> integrationRequestStatuses) {
        return select(integrationRequestStatuses.field(STATUS).as(STATUS),
                        INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION.as(INTEGRATION_VERSION))
                .from(INTEGRATION_REQUESTS)
                .join(INTEGRATION_REQUEST_ENTITIES)
                    .on(INTEGRATION_REQUESTS.ID.eq(INTEGRATION_REQUEST_ENTITIES.INTEGRATION_REQUEST_ID))
                .join(integrationRequestStatuses)
                    .on(INTEGRATION_REQUESTS.ID.eq(integrationRequestStatuses.field(INTEGRATION_REQUEST_ID)))
                .where(INTEGRATION_REQUEST_ENTITIES.ENTITY_ID.eq(entityIdField))
                .orderBy(integrationRequestStatuses.field(TIMESTAMP).desc())
                .limit(1);
    }

    //TODO: refactor
    /**
     * Подзапрос, выдающий статус запроса на интеграцию для сущности. Статус вида {@link TransferStatus}.
     */
    public static Select<? extends Record> buildCurrentRequestStatus(
            Field<String> entityIdField,
            Field<LocalDateTime> integrationVersionField,
            Table<? extends Record> integrationRequestStatuses) {
        List<String> errors =
                List.of(ERROR.name(), NOT_VALID_TO_TRANSFER.name(), FAILED_TRANSFER.name(), UNKNOWN.name());
        List<String> sent = List.of(POSTED.name(), SENT.name());
        List<String> success = List.of(SKIPPED_TRANSFER.name(), SUCCESS.name());

        return select(
                    when(INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION.isDistinctFrom(integrationVersionField)
                            .and(integrationVersionField.isNotNull()
                            .and(integrationVersionField.gt(INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION))),
                        val(TransferStatus.ACTUAL_VERSION_NOT_SENT.name()))
                    .when(integrationRequestStatuses.field(STATUS).in(errors), val(TransferStatus.ERROR.name()))
                    .when(integrationRequestStatuses.field(STATUS).in(sent), val(TransferStatus.SENT.name()))
                    .when(integrationRequestStatuses.field(STATUS).in(success), val(TransferStatus.SUCCESS.name()))
                    .as(STATUS))
                .from(INTEGRATION_REQUESTS)
                .join(INTEGRATION_REQUEST_ENTITIES)
                    .on(INTEGRATION_REQUESTS.ID.eq(INTEGRATION_REQUEST_ENTITIES.INTEGRATION_REQUEST_ID))
                .join(integrationRequestStatuses)
                    .on(INTEGRATION_REQUESTS.ID.eq(integrationRequestStatuses.field(INTEGRATION_REQUEST_ID)))
                .where(INTEGRATION_REQUEST_ENTITIES.ENTITY_ID.eq(entityIdField))
                .orderBy(integrationRequestStatuses.field(TIMESTAMP).desc())
                .limit(1);
    }
}
