package com.icicall.lukoil.superproject.db.reconciliations;

import com.icicall.lukoil.superproject.application.reconciliations.ReconciliationPositionsSearchQuery;
import com.icicall.lukoil.superproject.common.integration.reconciliations.ReconciliationActDto;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.TransferStatusConverter;
import com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUESTS;
import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_BODIES;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORY_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReconciliationPositionsSearchQueryImpl implements ReconciliationPositionsSearchQuery {
    Jooq jooq;

    @Override
    public List<ReconciliationActDto> perform(LocalDateTime since, LocalDateTime till, DataFlow dataFlow) {
        val currentRequestStatus = buildCurrentRequestStatus(dataFlow);
        val transferStatusConverter = new TransferStatusConverter();

        return jooq.create()
                .select(INTEGRATION_REQUEST_BODIES.ENTITY_ID,
                        INTEGRATION_REQUEST_BODIES.SERIALIZED_BODY,
                        currentRequestStatus.field(STATUS))
                .distinctOn(INTEGRATION_REQUEST_BODIES.ENTITY_ID)
                .from(INTEGRATION_REQUEST_BODIES)
                .join(INTEGRATION_REQUESTS)
                    .on(INTEGRATION_REQUEST_BODIES.INTEGRATION_REQUEST_ID.eq(INTEGRATION_REQUESTS.ID))
                .crossApply(currentRequestStatus)
                .where(INTEGRATION_REQUESTS.DATA_FLOW.eq(dataFlow.name())
                        .and(INTEGRATION_REQUESTS.TIMESTAMP.ge(since))
                        .and(INTEGRATION_REQUESTS.TIMESTAMP.lt(till)))
                .orderBy(INTEGRATION_REQUEST_BODIES.ENTITY_ID,
                        INTEGRATION_REQUEST_BODIES.ENTITY_INTEGRATION_VERSION.desc(),
                        INTEGRATION_REQUESTS.TIMESTAMP.desc())
                .fetch(r -> new ReconciliationActDto(
                        r.get(INTEGRATION_REQUEST_BODIES.ENTITY_ID),
                        r.get(INTEGRATION_REQUEST_BODIES.SERIALIZED_BODY),
                        r.get(currentRequestStatus.field(STATUS), transferStatusConverter)
                ));
    }

    private Select<? extends Record> buildCurrentRequestStatus(DataFlow dataFlow) {
        return IntegrationRequestStatusViews.buildCurrentRequestStatus(INTEGRATION_REQUEST_BODIES.ENTITY_ID,
                INTEGRATION_REQUEST_BODIES.ENTITY_INTEGRATION_VERSION,
                resolveIntegrationRequestStatuses(dataFlow),
                dataFlow);
    }

    private Table<? extends Record> resolveIntegrationRequestStatuses(DataFlow dataFlow) {
        if (dataFlow == DataFlow.ACTS) {
            return TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES;
        }
        if (dataFlow == DataFlow.INVENTORY_ACTS) {
            return INVENTORY_INTEGRATION_REQUEST_STATUSES;
        }
        throw new IllegalArgumentException("Unknown DataFlow: " + dataFlow);
    }
}
