package com.icicall.lukoil.superproject.db.views;

import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUESTS;
import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_STATUSES;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.select;

public class IntegrationRequestStatusViews {
    public static final Field<String> STATUS = field("status", String.class);

    /**
     * Подзапрос, выдающий статус запроса на интеграцию для сущности.
     */
    public static Select<? extends Record> buildCurrentRequestStatus(Field<String> entityIdField) {
        return select(INTEGRATION_REQUEST_STATUSES.STATUS.as(STATUS))
                .from(INTEGRATION_REQUESTS)
                .join(INTEGRATION_REQUEST_ENTITIES)
                    .on(INTEGRATION_REQUESTS.ID.eq(INTEGRATION_REQUEST_ENTITIES.INTEGRATION_REQUEST_ID))
                .join(INTEGRATION_REQUEST_STATUSES)
                    .on(INTEGRATION_REQUESTS.ID.eq(INTEGRATION_REQUEST_STATUSES.INTEGRATION_REQUEST_ID))
                .where(INTEGRATION_REQUEST_ENTITIES.ENTITY_ID.eq(entityIdField))
                .orderBy(INTEGRATION_REQUEST_STATUSES.TIMESTAMP.desc())
                .limit(1);
    }
}
