package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.TransportationOrderDiffersFromPlanBatchQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesModifiedView.buildComparisonQuery;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.noCondition;

//TODO: Remove this component
@Deprecated
@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderDiffersFromPlanBatchQueryImpl implements TransportationOrderDiffersFromPlanBatchQuery {

    Jooq jooq;

    @Override
    public boolean perform(@NonNull Integer planBatchId, @NonNull UUID transportationOrderId) {
        val queryParameter = PlanBatchModifyDeterminerQueryParameter.builder()
                .planBatchId(inline(planBatchId))
                .transportationOrderId(inline(transportationOrderId))
                .transportationOrderJoinCondition(TRANSPORTATION_ORDERS.ID.eq(transportationOrderId))
                .routeTelegramNumber(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER)
                .routeTelegramDate(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_DATE)
                .transportationOrderWhereCondition(noCondition())
                .shippingDocumentsJoinBuilder((planBatches, query) ->
                        query.leftJoin(SHIPPING_DOCUMENTS)
                                .on(SHIPPING_DOCUMENTS.ID.eq(planBatches.SHIPPING_DOCUMENT_ID)))
                .build();

        return jooq.create()
                .fetchExists(buildComparisonQuery(queryParameter));
    }
}
