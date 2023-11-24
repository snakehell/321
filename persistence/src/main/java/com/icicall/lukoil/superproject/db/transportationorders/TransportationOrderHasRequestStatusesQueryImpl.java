package com.icicall.lukoil.superproject.db.transportationorders;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderHasRequestStatusesQuery;
import com.icicall.lukoil.superproject.common.web.requests.RequestStatus;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderIntegrationRequestSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUESTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDER_INTEGRATION_REQUEST_STATUSES;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderHasRequestStatusesQueryImpl implements TransportationOrderHasRequestStatusesQuery {

    Jooq jooq;

    @Override
    public boolean perform(@NonNull TransportationOrderIntegrationRequestSearchCriteria searchCriteria) {
        var query = jooq.create()
                .select()
                .from(TRANSPORTATION_ORDER_INTEGRATION_REQUEST_STATUSES)
                .join(INTEGRATION_REQUESTS)
                .on(INTEGRATION_REQUESTS.ID
                        .eq(TRANSPORTATION_ORDER_INTEGRATION_REQUEST_STATUSES.INTEGRATION_REQUEST_ID))
                .where(buildCondition(searchCriteria));
        return jooq.create().fetchExists(query);
    }

    private Condition buildCondition(@NonNull TransportationOrderIntegrationRequestSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.getDataFlow() != null) {
            condition = condition.and(INTEGRATION_REQUESTS.DATA_FLOW.eq(searchCriteria.getDataFlow().name()));
        }

        if (searchCriteria.getTransportationOrderId() != null) {
            condition = condition.and(TRANSPORTATION_ORDER_INTEGRATION_REQUEST_STATUSES.ENTITY_ID
                    .eq(searchCriteria.getTransportationOrderId().toString()));
        }

        List<RequestStatus> requestStatuses = searchCriteria.getRequestStatuses();
        if (!requestStatuses.isEmpty()) {
            condition = condition.and(TRANSPORTATION_ORDER_INTEGRATION_REQUEST_STATUSES.STATUS.in(requestStatuses));
        }

        return condition;
    }
}
