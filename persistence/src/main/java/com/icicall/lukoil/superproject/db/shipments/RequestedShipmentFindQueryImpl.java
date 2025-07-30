package com.icicall.lukoil.superproject.db.shipments;

import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RequestedShipmentFindQueryImpl implements RequestedEntitiesFindQuery<Shipment> {

    Jooq jooq;

    @Override
    public Collection<Shipment> perform(UUID integrationRequestId) {
        val query = jooq.create()
                .select(SHIPMENTS.asterisk())
                .from(SHIPMENTS)
                .join(INTEGRATION_REQUEST_ENTITIES)
                    .on(INTEGRATION_REQUEST_ENTITIES.ENTITY_ID.eq(SHIPMENTS.ID.cast(String.class)))
                .where(INTEGRATION_REQUEST_ENTITIES.INTEGRATION_REQUEST_ID.eq(integrationRequestId));

        return jooq.fetch(query, Shipment.class);
    }
}
