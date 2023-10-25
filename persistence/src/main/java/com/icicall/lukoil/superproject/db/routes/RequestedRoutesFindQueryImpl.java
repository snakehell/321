package com.icicall.lukoil.superproject.db.routes;

import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RequestedRoutesFindQueryImpl implements RequestedEntitiesFindQuery<Route> {
    Jooq jooq;

    @Override
    public Collection<Route> perform(UUID integrationRequestId) {
        val query = jooq.create()
                .select(ROUTES.asterisk())
                .from(ROUTES)
                .join(INTEGRATION_REQUEST_ENTITIES)
                    .on(INTEGRATION_REQUEST_ENTITIES.ENTITY_ID.eq(ROUTES.ID.cast(String.class)))
                .where(INTEGRATION_REQUEST_ENTITIES.INTEGRATION_REQUEST_ID.eq(integrationRequestId));
        Collection<Route> found = jooq.fetch(query, Route.class);
        found.forEach(r -> r.getRouteSections().size());

        return found;
    }
}
