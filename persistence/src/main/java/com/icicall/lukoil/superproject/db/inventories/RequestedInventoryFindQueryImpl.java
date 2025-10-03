package com.icicall.lukoil.superproject.db.inventories;

import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORIES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RequestedInventoryFindQueryImpl implements RequestedEntitiesFindQuery<Inventory> {
    Jooq jooq;

    @Override
    public Collection<Inventory> perform(UUID integrationRequestId) {
        val query = jooq.create()
                .select(INVENTORIES.asterisk())
                .from(INVENTORIES)
                .join(INTEGRATION_REQUEST_ENTITIES)
                    .on(INTEGRATION_REQUEST_ENTITIES.ENTITY_ID.eq(INVENTORIES.ID.cast(String.class)))
                    .and(INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION.isNull()
                            .or(INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION
                                    .eq(INVENTORIES.APPROVAL_STATUS_TIMESTAMP)))
                .where(INTEGRATION_REQUEST_ENTITIES.INTEGRATION_REQUEST_ID.eq(integrationRequestId));
        return jooq.fetch(query, Inventory.class);
    }
}
