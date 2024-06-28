package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RequestedTankerloadFindQueryImpl implements RequestedEntitiesFindQuery<Tankerload> {

    Jooq jooq;

    @Override
    public Collection<Tankerload> perform(UUID integrationRequestId) {
        val query = jooq.create()
                .select(TANKERLOADS.asterisk())
                .from(TANKERLOADS)
                .join(INTEGRATION_REQUEST_ENTITIES)
                .on(INTEGRATION_REQUEST_ENTITIES.ENTITY_ID.eq(TANKERLOADS.ID.cast(String.class)))
                .where(INTEGRATION_REQUEST_ENTITIES.INTEGRATION_REQUEST_ID.eq(integrationRequestId));
        return jooq.fetch(query, Tankerload.class);
    }
}
