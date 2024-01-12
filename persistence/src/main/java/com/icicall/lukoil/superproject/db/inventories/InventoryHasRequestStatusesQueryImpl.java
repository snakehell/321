package com.icicall.lukoil.superproject.db.inventories;

import com.icicall.lukoil.superproject.application.inventories.InventoryHasRequestStatusesQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryIntegrationRequestSearchCriteria;
import com.icicall.lukoil.superproject.common.web.requests.RequestStatus;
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
import static com.icicall.lukoil.superproject.db.Tables.INVENTORY_INTEGRATION_REQUEST_STATUSES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryHasRequestStatusesQueryImpl implements InventoryHasRequestStatusesQuery {
    Jooq jooq;

    @Override
    public boolean perform(@NonNull InventoryIntegrationRequestSearchCriteria searchCriteria) {
        var query = jooq.create()
                .select()
                .from(INVENTORY_INTEGRATION_REQUEST_STATUSES)
                .join(INTEGRATION_REQUESTS)
                    .on(INTEGRATION_REQUESTS.ID.eq(INVENTORY_INTEGRATION_REQUEST_STATUSES.INTEGRATION_REQUEST_ID))
                .where(buildCondition(searchCriteria));
        return jooq.create().fetchExists(query);
    }

    private Condition buildCondition(@NonNull InventoryIntegrationRequestSearchCriteria searchCriteria) {
        Condition condition = INTEGRATION_REQUESTS.DATA_FLOW.eq(DataFlow.INVENTORY_ACTS.name());

        if (searchCriteria.getInventoryId() != null) {
            condition = condition.and(INVENTORY_INTEGRATION_REQUEST_STATUSES.ENTITY_ID
                    .eq(searchCriteria.getInventoryId().toString()));
        }

        List<RequestStatus> requestStatuses = searchCriteria.getRequestStatuses();
        if (!requestStatuses.isEmpty()) {
            condition = condition.and(INVENTORY_INTEGRATION_REQUEST_STATUSES.STATUS.in(requestStatuses));
        }

        return condition;
    }
}
