package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RequestedTransshipmentActPositionsFindQueryImpl
        implements RequestedEntitiesFindQuery<TransshipmentActPosition> {
    Jooq jooq;

    //TODO: get only changes
    @Override
    public Collection<TransshipmentActPosition> perform(UUID integrationRequestId) {
        val query = jooq.create()
                .select(TRANSSHIPMENT_ACT_POSITIONS.asterisk())
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(INTEGRATION_REQUEST_ENTITIES)
                    .on(INTEGRATION_REQUEST_ENTITIES.ENTITY_ID.eq(TRANSSHIPMENT_ACTS.ID.cast(String.class)))
                    .and(INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION
                            .eq(TRANSSHIPMENT_ACTS.APPROVAL_STATUS_TIMESTAMP))
                .where(INTEGRATION_REQUEST_ENTITIES.INTEGRATION_REQUEST_ID.eq(integrationRequestId));
        return jooq.fetch(query, TransshipmentActPosition.class);
    }
}
