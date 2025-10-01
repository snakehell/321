package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.TransportationOrderDiffersFromPlanBatchQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_CARGO_DECLARATIONS;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesModifiedView.buildEqualCondition;
import static org.jooq.impl.DSL.not;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderDiffersFromPlanBatchQueryImpl implements TransportationOrderDiffersFromPlanBatchQuery {

    Jooq jooq;

    @Override
    public boolean perform(@NonNull Integer planBatchId, @NonNull UUID transportationOrderId) {
        var query = jooq.create()
                .select(PLAN_BATCHES.ID)
                .from(PLAN_BATCHES)
                .join(TRANSPORTATION_ORDERS)
                    .on(TRANSPORTATION_ORDERS.ID.eq(transportationOrderId))
                .leftJoin(SHIPPING_DOCUMENTS).on(SHIPPING_DOCUMENTS.ID.eq(PLAN_BATCHES.SHIPPING_DOCUMENT_ID))
                .leftJoin(CUSTOM_CARGO_DECLARATIONS)
                    .on(CUSTOM_CARGO_DECLARATIONS.ID.eq(PLAN_BATCHES.TEMPORARY_CUSTOM_DECLARATION_ID))
                .leftJoin(TANKERLOAD_POSITIONS)
                    .on(TANKERLOAD_POSITIONS.INITIAL.isTrue()
                        .and(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID)))
                .leftJoin(TANKERLOADS)
                    .on(TANKERLOADS.ID.eq(TANKERLOAD_POSITIONS.TANKERLOAD_ID))
                .where(PLAN_BATCHES.ID.eq(planBatchId)
                        .and(not(buildEqualCondition(PLAN_BATCHES,
                                SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                                SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_DATE))))
                .limit(1);
        return jooq.create().fetchExists(query);
    }
}
