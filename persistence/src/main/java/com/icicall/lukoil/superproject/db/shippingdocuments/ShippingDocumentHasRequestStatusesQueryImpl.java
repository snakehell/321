package com.icicall.lukoil.superproject.db.shippingdocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentHasRequestStatusesQuery;
import com.icicall.lukoil.superproject.common.web.requests.RequestStatus;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentIntegrationRequestSearchCriteria;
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
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentHasRequestStatusesQueryImpl implements ShippingDocumentHasRequestStatusesQuery {

    Jooq jooq;

    @Override
    public boolean perform(@NonNull ShippingDocumentIntegrationRequestSearchCriteria searchCriteria) {
        var query = jooq.create()
                .select()
                .from(SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES)
                .join(INTEGRATION_REQUESTS)
                .on(INTEGRATION_REQUESTS.ID
                        .eq(SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES.INTEGRATION_REQUEST_ID))
                .where(buildCondition(searchCriteria));
        return jooq.create().fetchExists(query);
    }

    private Condition buildCondition(@NonNull ShippingDocumentIntegrationRequestSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.getDataFlow() != null) {
            condition = condition.and(INTEGRATION_REQUESTS.DATA_FLOW.eq(searchCriteria.getDataFlow().name()));
        }

        if (searchCriteria.getShippingDocumentId() != null) {
            condition = condition.and(SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES.ENTITY_ID
                    .eq(searchCriteria.getShippingDocumentId().toString()));
        }

        List<RequestStatus> requestStatuses = searchCriteria.getRequestStatuses();
        if (!requestStatuses.isEmpty()) {
            condition = condition.and(SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES.STATUS.in(requestStatuses));
        }

        return condition;
    }
}
