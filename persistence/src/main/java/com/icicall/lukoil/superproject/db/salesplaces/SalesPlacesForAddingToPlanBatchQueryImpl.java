package com.icicall.lukoil.superproject.db.salesplaces;

import com.icicall.lukoil.superproject.application.salesplaces.SalesPlacesForAddingToPlanBatchQuery;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.CARGO_FLOWS;
import static com.icicall.lukoil.superproject.db.Tables.CARGO_FLOWS_BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.SALES_PLACES;
import static com.icicall.lukoil.superproject.db.tables.SalesPlacesSupplyDirections.SALES_PLACES_SUPPLY_DIRECTIONS;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SalesPlacesForAddingToPlanBatchQueryImpl implements SalesPlacesForAddingToPlanBatchQuery {

    Jooq jooq;

    @Override
    public List<SalesPlace> perform(@NonNull SalesPlaceSearchCriteria searchCriteria) {
        var query = jooq.create()
                .selectDistinct(SALES_PLACES.asterisk())
                .from(CARGO_FLOWS)
                .join(SALES_PLACES)
                    .on(SALES_PLACES.ID.eq(CARGO_FLOWS.SALES_PLACES_ID))
                .leftJoin(SALES_PLACES_SUPPLY_DIRECTIONS)
                    .on(SALES_PLACES_SUPPLY_DIRECTIONS.SALES_PLACE_ID.eq(SALES_PLACES.ID))
                .leftJoin(CARGO_FLOWS_BUSINESS_OPERATIONS)
                    .on(CARGO_FLOWS_BUSINESS_OPERATIONS.CARGO_FLOW_ID.eq(CARGO_FLOWS.ID))
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, SalesPlace.class);
    }

    private Condition buildCondition(@NonNull SalesPlaceSearchCriteria searchCriteria) {
        Condition condition = CARGO_FLOWS.ACTIVE.isTrue();

        if (StringUtils.hasText(searchCriteria.getUsername())) {
            val salesPlaceRestriction = buildUserRestrictionCondition(
                    searchCriteria.getUsername(),
                    SALES_PLACES.ID,
                    UUID.class,
                    UserRestrictionType.SALES_PLACE);

            condition = condition.and(salesPlaceRestriction);
        }

        if (searchCriteria.getMarket() != null) {
            condition = condition.and(CARGO_FLOWS.MARKET.eq(searchCriteria.getMarket().name()));
        }

        if (searchCriteria.getProducer() != null) {
            condition = condition.and(CARGO_FLOWS.PRODUCER_ID.eq(searchCriteria.getProducer().getId()));
        }

        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(CARGO_FLOWS.CARGO_TYPE.eq(searchCriteria.getCargoType().name()));
        }

        UUID supplyDirectionId = searchCriteria.getSupplyDirectionId();
        if (supplyDirectionId != null) {
            condition = condition.and(SALES_PLACES_SUPPLY_DIRECTIONS.SUPPLY_DIRECTION_ID.eq(supplyDirectionId));
        }

        UUID businessOperationId = searchCriteria.getBusinessOperationId();
        if (businessOperationId != null) {
            condition = condition.and(CARGO_FLOWS_BUSINESS_OPERATIONS.BUSINESS_OPERATION_ID.eq(businessOperationId));
        }

        return condition;
    }
}
