package com.icicall.lukoil.superproject.db.tankers;

import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RequestedTankerFindQueryImpl implements RequestedEntitiesFindQuery<Tanker> {
    Jooq jooq;

    @Override
    public Collection<Tanker> perform(UUID integrationRequestId) {
        val query = jooq.create()
                .select(TANKERS.asterisk())
                .from(TANKERS)
                .join(INTEGRATION_REQUEST_ENTITIES)
                    .on(INTEGRATION_REQUEST_ENTITIES.ENTITY_ID.eq(TANKERS.ID.cast(String.class)))
                    .and(INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION.eq(TANKERS.LAST_CHANGE_TIMESTAMP)
                            .or(INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION.isNull()
                                    .and(TANKERS.LAST_CHANGE_TIMESTAMP.isNull())))
                .where(INTEGRATION_REQUEST_ENTITIES.INTEGRATION_REQUEST_ID.eq(integrationRequestId));
        return jooq.fetch(query, Tanker.class);
    }
}
