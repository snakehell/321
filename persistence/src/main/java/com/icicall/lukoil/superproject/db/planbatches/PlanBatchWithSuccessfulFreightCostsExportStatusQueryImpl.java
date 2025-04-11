package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchWithSuccessfulFreightCostExportStatusQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.planbatches.PlanBatchShippingDocumentShortData;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static org.jooq.impl.DSL.inline;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchWithSuccessfulFreightCostsExportStatusQueryImpl
        implements PlanBatchWithSuccessfulFreightCostExportStatusQuery {
    Jooq jooq;

    @Override
    public List<PlanBatchShippingDocumentShortData> perform(@NotNull Collection<Integer> planBatchesIds) {
        val currentFreightCostsRequestStatus =
                buildCurrentRequestStatus(SHIPPING_DOCUMENTS.ID.cast(String.class),
                        inline(null, INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION),
                        SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES,
                        DataFlow.FREIGHT_COSTS)
                        .asTable("freight_costs_transfer_status");

        val query = jooq.create()
                .select(PLAN_BATCHES.ID,
                        SHIPPING_DOCUMENTS.ID)
                .from(PLAN_BATCHES)
                .join(SHIPPING_DOCUMENTS).on(SHIPPING_DOCUMENTS.ID.eq(PLAN_BATCHES.SHIPPING_DOCUMENT_ID))
                .outerApply(currentFreightCostsRequestStatus)
                .where(currentFreightCostsRequestStatus.field(STATUS).eq(TransferStatus.SUCCESS.name())
                        .and(PLAN_BATCHES.ID.in(planBatchesIds)));

        return query.fetch(r ->
                new PlanBatchShippingDocumentShortData(r.get(PLAN_BATCHES.ID), r.get(SHIPPING_DOCUMENTS.ID)));
    }
}
