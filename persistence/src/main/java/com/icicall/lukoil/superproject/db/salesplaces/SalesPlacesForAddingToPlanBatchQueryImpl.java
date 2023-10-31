package com.icicall.lukoil.superproject.db.salesplaces;

import com.icicall.lukoil.superproject.application.salesplaces.SalesPlacesForAddingToPlanBatchQuery;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.CARGO_FLOWS;
import static com.icicall.lukoil.superproject.db.Tables.SALES_PLACES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SalesPlacesForAddingToPlanBatchQueryImpl implements SalesPlacesForAddingToPlanBatchQuery {

    Jooq jooq;

    @Override
    public List<SalesPlace> perform(@NonNull PlanBatchDto planBatch) {
        var query = jooq.create()
                .selectDistinct(SALES_PLACES.asterisk())
                .from(CARGO_FLOWS)
                .join(SALES_PLACES)
                .on(SALES_PLACES.ID.eq(CARGO_FLOWS.SALES_PLACES_ID))
                .where(CARGO_FLOWS.MARKET.eq(planBatch.getMarket().name())
                        .and(CARGO_FLOWS.PRODUCER_ID.eq(planBatch.getProducer().getId()))
                        .and(CARGO_FLOWS.CARGO_TYPE.eq(planBatch.getCargoType().name())));
        return jooq.fetch(query, SalesPlace.class);
    }
}
