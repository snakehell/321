package com.icicall.lukoil.superproject.db.views;

import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import lombok.val;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.Table;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUESTS;
import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.ERROR;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.FAILED_TRANSFER;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.NOT_VALID_TO_TRANSFER;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.POSTED;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.SENT;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.SKIPPED_TRANSFER;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.SUCCESS;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.UNKNOWN;
import static org.jooq.impl.DSL.boolOr;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.trueCondition;
import static org.jooq.impl.DSL.val;
import static org.jooq.impl.DSL.when;

public class IntegrationRequestStatusViews {
    public static final Field<String> STATUS = field("STATUS", String.class);
    public static final Field<LocalDateTime> INTEGRATION_VERSION = field("integrationVersion", LocalDateTime.class);
    private static final Field<UUID> INTEGRATION_REQUEST_ID = field("INTEGRATION_REQUEST_ID", UUID.class);
    private static final Field<LocalDateTime> TIMESTAMP = field("TIMESTAMP", LocalDateTime.class);

    /**
     * Подзапрос, выдающий статус запроса на интеграцию для сущности. Статус вида {@link TransferStatus}.
     */
    public static Select<? extends Record> buildCurrentRequestStatus(
            Field<String> entityIdField,
            Field<LocalDateTime> integrationVersionField,
            Table<? extends Record> integrationRequestStatuses) {
        return buildCurrentRequestStatus(entityIdField, integrationVersionField, integrationRequestStatuses, null);
    }

    //TODO: refactor
    /**
     * Подзапрос, выдающий статус запроса на интеграцию для сущности. Статус вида {@link TransferStatus}.
     */
    public static Select<? extends Record> buildCurrentRequestStatus(
            Field<String> entityIdField,
            Field<LocalDateTime> integrationVersionField,
            Table<? extends Record> integrationRequestStatuses,
            DataFlow dataFlow) {
        List<String> errors =
                List.of(ERROR.name(), NOT_VALID_TO_TRANSFER.name(), FAILED_TRANSFER.name(), UNKNOWN.name());
        List<String> sent = List.of(POSTED.name(), SENT.name());
        List<String> success = List.of(SKIPPED_TRANSFER.name(), SUCCESS.name());

        Field<LocalDateTime> integrationRequestTimestamp = field("integrationRequestTimestamp", LocalDateTime.class);
        Field<String> answeredEntityId = field("ANSWERED_ENTITY_ID", String.class);
        Field<LocalDateTime> answeredTimestamp = field("ANSWERED_TIMESTAMP", LocalDateTime.class);
        Field<Boolean> answer = field("ANSWER", Boolean.class);
        Field<String> integrationRequestStatus = field("STATUS", String.class);
        Field<LocalDateTime> integrationRequestStatusTimestamp = field("TIMESTAMP", LocalDateTime.class);

        val integrationRequestLastStatuses = select(
                    INTEGRATION_REQUESTS.ID.as(ID),
                    INTEGRATION_REQUESTS.TIMESTAMP.as(integrationRequestTimestamp),
                    INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION.as(INTEGRATION_VERSION),
                    field(integrationRequestStatuses.field(answeredEntityId).isNotNull()
                                .or(integrationRequestStatuses.field(answeredTimestamp).isNotNull()))
                            .as(answer),
                    integrationRequestStatuses.field(integrationRequestStatus).as(integrationRequestStatus),
                    integrationRequestStatuses.field(integrationRequestStatusTimestamp)
                            .as(integrationRequestStatusTimestamp))
                .distinctOn(INTEGRATION_REQUESTS.ID,
                        INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION,
                        integrationRequestStatuses.field(answeredEntityId))
                .from(INTEGRATION_REQUESTS)
                .join(INTEGRATION_REQUEST_ENTITIES)
                    .on(INTEGRATION_REQUESTS.ID.eq(INTEGRATION_REQUEST_ENTITIES.INTEGRATION_REQUEST_ID))
                .join(integrationRequestStatuses)
                    .on(INTEGRATION_REQUESTS.ID.eq(integrationRequestStatuses.field(INTEGRATION_REQUEST_ID)))
                .where(INTEGRATION_REQUEST_ENTITIES.ENTITY_ID.eq(entityIdField))
                    .and(dataFlow != null
                            ? INTEGRATION_REQUESTS.DATA_FLOW.eq(dataFlow.name())
                            : trueCondition())
                    .and(INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION.isNull()
                            .or(INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION.le(integrationVersionField)))
                .orderBy(INTEGRATION_REQUESTS.ID,
                        INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION,
                        integrationRequestStatuses.field(answeredEntityId),
                        INTEGRATION_REQUESTS.TIMESTAMP.desc(),
                        integrationRequestStatuses.field(integrationRequestStatusTimestamp).desc());

        return select(when(boolOr(integrationRequestLastStatuses.field(INTEGRATION_VERSION)
                            .isDistinctFrom(integrationVersionField)
                        .and(integrationVersionField.isNotNull()
                        .and(integrationVersionField.gt(integrationRequestLastStatuses.field(INTEGRATION_VERSION))))),
                        val(TransferStatus.ACTUAL_VERSION_NOT_SENT.name()))
                    .when(boolOr(integrationRequestLastStatuses.field(INTEGRATION_VERSION)
                                .isNotDistinctFrom(integrationVersionField)
                            .and(integrationRequestLastStatuses.field(integrationRequestStatus).in(errors))),
                            val(TransferStatus.ERROR.name()))
                    .when(boolOr(integrationRequestLastStatuses.field(INTEGRATION_VERSION)
                                .isNotDistinctFrom(integrationVersionField)
                            .and(integrationRequestLastStatuses.field(integrationRequestStatus).in(sent))),
                            val(TransferStatus.SENT.name()))
                    .when(boolOr(integrationRequestLastStatuses.field(INTEGRATION_VERSION)
                                .isNotDistinctFrom(integrationVersionField)
                            .and(integrationRequestLastStatuses.field(integrationRequestStatus).in(success))),
                            val(TransferStatus.SUCCESS.name()))
                    .as(STATUS))
                .from(integrationRequestLastStatuses)
                .groupBy(integrationRequestLastStatuses.field(ID),
                        integrationRequestLastStatuses.field(integrationRequestTimestamp),
                        integrationRequestLastStatuses.field(INTEGRATION_VERSION),
                        integrationRequestLastStatuses.field(answer))
                .orderBy(integrationRequestLastStatuses.field(INTEGRATION_VERSION).desc(),
                        integrationRequestLastStatuses.field(integrationRequestTimestamp).desc(),
                        integrationRequestLastStatuses.field(answer).desc())
                .limit(1);
    }
}
