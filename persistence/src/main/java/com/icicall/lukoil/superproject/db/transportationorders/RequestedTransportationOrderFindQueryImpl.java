package com.icicall.lukoil.superproject.db.transportationorders;

import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RequestedTransportationOrderFindQueryImpl implements RequestedEntitiesFindQuery<TransportationOrder> {
    Jooq jooq;

    @Override
    public Collection<TransportationOrder> perform(UUID integrationRequestId) {
        val query = jooq.create()
                .select(TRANSPORTATION_ORDERS.asterisk())
                .from(TRANSPORTATION_ORDERS)
                .join(INTEGRATION_REQUEST_ENTITIES)
                    .on(INTEGRATION_REQUEST_ENTITIES.ENTITY_ID.eq(TRANSPORTATION_ORDERS.ID.cast(String.class)))
                .where(INTEGRATION_REQUEST_ENTITIES.INTEGRATION_REQUEST_ID.eq(integrationRequestId));
        return jooq.fetch(query, TransportationOrder.class);
    }
}
