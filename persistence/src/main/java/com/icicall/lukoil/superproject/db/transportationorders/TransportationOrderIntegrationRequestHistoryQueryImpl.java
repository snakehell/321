package com.icicall.lukoil.superproject.db.transportationorders;

import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.requests.IntegrationRequestHistoryQueryImpl;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDER_INTEGRATION_REQUEST_STATUSES;

@Repository
@Transactional(readOnly = true)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderIntegrationRequestHistoryQueryImpl
        extends IntegrationRequestHistoryQueryImpl<TransportationOrder> {

    public TransportationOrderIntegrationRequestHistoryQueryImpl(Jooq jooq) {
        super(jooq);
    }

    @Override
    protected Table<? extends Record> getStatusTable() {
        return TRANSPORTATION_ORDER_INTEGRATION_REQUEST_STATUSES;
    }

    @Override
    protected Field<UUID> getIntegrationRequestId() {
        return TRANSPORTATION_ORDER_INTEGRATION_REQUEST_STATUSES.INTEGRATION_REQUEST_ID;
    }

    @Override
    protected Field<String> getEntityId() {
        return TRANSPORTATION_ORDER_INTEGRATION_REQUEST_STATUSES.ENTITY_ID;
    }

    @Override
    protected Field<String> getAnsweredEntityId() {
        return TRANSPORTATION_ORDER_INTEGRATION_REQUEST_STATUSES.ANSWERED_ENTITY_ID;
    }

    @Override
    protected Field<LocalDateTime> getStatusTimestamp() {
        return TRANSPORTATION_ORDER_INTEGRATION_REQUEST_STATUSES.TIMESTAMP;
    }

    @Override
    protected Field<String> getExternalCode() {
        return TRANSPORTATION_ORDER_INTEGRATION_REQUEST_STATUSES.EXTERNAL_CODE;
    }

    @Override
    protected Field<String> getStatus() {
        return TRANSPORTATION_ORDER_INTEGRATION_REQUEST_STATUSES.STATUS;
    }

    @Override
    protected Field<String> getMessage() {
        return TRANSPORTATION_ORDER_INTEGRATION_REQUEST_STATUSES.MESSAGE;
    }
}
