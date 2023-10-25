package com.icicall.lukoil.superproject.db.routes;

import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.requests.IntegrationResponseProcessableCheckQueryImpl;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.ROUTE_INTEGRATION_REQUEST_STATUSES;

@Repository
@Transactional(readOnly = true)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteIntegrationResponseProcessableCheckQueryImpl
        extends IntegrationResponseProcessableCheckQueryImpl<Route> {

    public RouteIntegrationResponseProcessableCheckQueryImpl(Jooq jooq) {
        super(jooq);
    }

    @Override
    protected Table<? extends Record> getStatusTable() {
        return ROUTE_INTEGRATION_REQUEST_STATUSES;
    }

    @Override
    protected Field<UUID> getIntegrationRequestId() {
        return ROUTE_INTEGRATION_REQUEST_STATUSES.INTEGRATION_REQUEST_ID;
    }

    @Override
    protected Field<String> getAnsweredEntityId() {
        return ROUTE_INTEGRATION_REQUEST_STATUSES.ANSWERED_ENTITY_ID;
    }

    @Override
    protected Field<LocalDateTime> getStatusTimestamp() {
        return ROUTE_INTEGRATION_REQUEST_STATUSES.ANSWERED_TIMESTAMP;
    }

    @Override
    protected Field<String> getStatus() {
        return ROUTE_INTEGRATION_REQUEST_STATUSES.STATUS;
    }
}
