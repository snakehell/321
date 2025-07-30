package com.icicall.lukoil.superproject.db.shipments;

import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.requests.IntegrationRequestHistoryQueryImpl;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_INTEGRATION_REQUEST_STATUSES;

@Repository
@Transactional(readOnly = true)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentIntegrationRequestHistoryQueryImpl extends IntegrationRequestHistoryQueryImpl<Shipment> {

    public ShipmentIntegrationRequestHistoryQueryImpl(Jooq jooq) {
        super(jooq);
    }

    @Override
    protected Table<? extends Record> getStatusTable() {
        return SHIPMENT_INTEGRATION_REQUEST_STATUSES;
    }

    @Override
    protected Field<UUID> getIntegrationRequestId() {
        return SHIPMENT_INTEGRATION_REQUEST_STATUSES.INTEGRATION_REQUEST_ID;
    }

    @Override
    protected Field<String> getEntityId() {
        return SHIPMENT_INTEGRATION_REQUEST_STATUSES.ENTITY_ID;
    }

    @Override
    protected Field<String> getAnsweredEntityId() {
        return SHIPMENT_INTEGRATION_REQUEST_STATUSES.ANSWERED_ENTITY_ID;
    }

    @Override
    protected Field<LocalDateTime> getStatusTimestamp() {
        return SHIPMENT_INTEGRATION_REQUEST_STATUSES.TIMESTAMP;
    }

    @Override
    protected Field<String> getExternalCode() {
        return SHIPMENT_INTEGRATION_REQUEST_STATUSES.EXTERNAL_CODE;
    }

    @Override
    protected Field<String> getStatus() {
        return SHIPMENT_INTEGRATION_REQUEST_STATUSES.STATUS;
    }

    @Override
    protected Field<String> getMessage() {
        return SHIPMENT_INTEGRATION_REQUEST_STATUSES.MESSAGE;
    }
}
