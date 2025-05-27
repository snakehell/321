package com.icicall.lukoil.superproject.db.cargoflows;

import com.icicall.lukoil.superproject.application.cargoflows.CargoFlows;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.tables.RouteNodes;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.cargoflows.CargoFlow;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.CARGO_FLOWS;
import static com.icicall.lukoil.superproject.db.Tables.CARGO_FLOWS_BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SALES_PLACES;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoFlowsImpl implements CargoFlows {
    private static final RouteNodes DEPARTURE_POINT = ROUTE_NODES.as("departure_point");
    private static final RouteNodes DESTINATION_POINT = ROUTE_NODES.as("destination_point");

    Jooq jooq;
    EntityManager entityManager;

    @Override
    @Transactional
    public CargoFlow add(CargoFlow cargoFlow) {
        return entityManager.merge(cargoFlow);
    }

    @Override
    public CargoFlow get(UUID id) {
        return entityManager.find(CargoFlow.class, id);
    }

    @Override
    public List<CargoFlow> getAll(@NonNull CargoFlowSearchCriteria searchCriteria) {

        val query = jooq.create()
                .select()
                .from(CARGO_FLOWS)
                .join(COUNTERPARTIES).on(CARGO_FLOWS.PRODUCER_ID.eq(COUNTERPARTIES.ID))
                .join(DEPARTURE_POINT).on(CARGO_FLOWS.DEPARTURE_POINT_ID.eq(DEPARTURE_POINT.ID))
                .leftJoin(DESTINATION_POINT).on(CARGO_FLOWS.DESTINATION_POINT_ID.eq(DESTINATION_POINT.ID))
                .leftJoin(SALES_PLACES).on(CARGO_FLOWS.SALES_PLACES_ID.eq(SALES_PLACES.ID))
                .where(buildCondition(searchCriteria));

        return jooq.fetch(query, CargoFlow.class);
    }

    @Override
    public Optional<CargoFlow> findSingle(@NonNull CargoFlowSearchCriteria searchCriteria) {
        val cargoFlowId = field("cargo_flow_id", UUID.class);
        val foundCount = field("found_count", Integer.class);
        val foundCargoFlowsByCondition = select(CARGO_FLOWS.ID.as(cargoFlowId),
                count().over().as(foundCount))
                .select()
                .from(CARGO_FLOWS)
                .where(buildCondition(searchCriteria));

        val query = jooq.create()
                .select(CARGO_FLOWS.asterisk())
                .from(CARGO_FLOWS)
                .join(foundCargoFlowsByCondition)
                    .on(foundCargoFlowsByCondition.field(cargoFlowId).eq(CARGO_FLOWS.ID))
                .where(foundCargoFlowsByCondition.field(foundCount).eq(1));

        return jooq.fetchOptional(query, CargoFlow.class);
    }

    private Condition buildCondition(CargoFlowSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.getActive() != null) {
            condition = condition.and(CARGO_FLOWS.ACTIVE.eq(searchCriteria.getActive()));
        }

        if (searchCriteria.isRestricted()) {
            val producerRestriction = buildUserRestrictionCondition(
                    searchCriteria.getUsername(),
                    CARGO_FLOWS.PRODUCER_ID,
                    UUID.class,
                    UserRestrictionType.PRODUCER);

            val salesPlaceRestriction = buildUserRestrictionCondition(searchCriteria.getUsername(),
                    CARGO_FLOWS.SALES_PLACES_ID,
                    UUID.class,
                    UserRestrictionType.SALES_PLACE);

            condition = condition
                    .and(producerRestriction)
                    .and(salesPlaceRestriction);
        }

        if (searchCriteria.getProducer() != null) {
            condition = condition.and(CARGO_FLOWS.PRODUCER_ID.eq(searchCriteria.getProducer().getId()));
        }

        if (searchCriteria.getDeparturePoint() != null) {
            condition = condition.and(CARGO_FLOWS.DEPARTURE_POINT_ID.eq(searchCriteria.getDeparturePoint().getId()));
        }

        if (searchCriteria.getDestinationPoint() != null) {
            condition = condition.and(
                    CARGO_FLOWS.DESTINATION_POINT_ID.eq(searchCriteria.getDestinationPoint().getId()));
        }

        if (searchCriteria.getSalesPlace() != null) {
            condition = condition.and(CARGO_FLOWS.SALES_PLACES_ID.eq(searchCriteria.getSalesPlace().getId()));
        }

        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(CARGO_FLOWS.CARGO_TYPE.eq(searchCriteria.getCargoType().name()));
        }

        if (searchCriteria.getMarket() != null) {
            condition = condition.and(CARGO_FLOWS.MARKET.eq(searchCriteria.getMarket().name()));
        }

        if (StringUtils.hasText(searchCriteria.getProducerNameTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getProducerNameTemplate());

            condition = condition.and(COUNTERPARTIES.NAME.likeIgnoreCase(pattern)
                    .or(COUNTERPARTIES.FULL_NAME.likeIgnoreCase(pattern))
                    .or(COUNTERPARTIES.SHORT_NAME.likeIgnoreCase(pattern))
                    .or(COUNTERPARTIES.ENGLISH_NAME.likeIgnoreCase(pattern)));
        }

        if (StringUtils.hasText(searchCriteria.getDeparturePointNameTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getDeparturePointNameTemplate());

            condition = condition.and(DEPARTURE_POINT.NAME.likeIgnoreCase(pattern)
                    .or(DEPARTURE_POINT.KNOTE.likeIgnoreCase(pattern)));
        }

        if (StringUtils.hasText(searchCriteria.getDestinationPointNameTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getDestinationPointNameTemplate());

            condition = condition.and(DESTINATION_POINT.NAME.likeIgnoreCase(pattern)
                    .or(DESTINATION_POINT.KNOTE.likeIgnoreCase(pattern)));
        }

        if (StringUtils.hasText(searchCriteria.getSalesPlaceNameTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getSalesPlaceNameTemplate());

            condition = condition.and(SALES_PLACES.NAME.likeIgnoreCase(pattern)
                    .or(SALES_PLACES.FULL_NAME.likeIgnoreCase(pattern))
                    .or(SALES_PLACES.ENGLISH_NAME.likeIgnoreCase(pattern))
                    .or(SALES_PLACES.EXTERNAL_CODE.likeIgnoreCase(pattern)));
        }

        List<BusinessOperationDto> businessOperations = searchCriteria.getBusinessOperations();
        if (!CollectionUtils.isEmpty(businessOperations)) {
            List<UUID> businessOperationIds = businessOperations.stream()
                    .map(BusinessOperationDto::getId)
                    .collect(Collectors.toList());

            condition = condition.andExists(selectOne()
                    .from(CARGO_FLOWS_BUSINESS_OPERATIONS)
                    .where(CARGO_FLOWS_BUSINESS_OPERATIONS.CARGO_FLOW_ID.eq(CARGO_FLOWS.ID)
                            .and(CARGO_FLOWS_BUSINESS_OPERATIONS.BUSINESS_OPERATION_ID.in(businessOperationIds))));
        }

        if (searchCriteria.getTransportable() != null) {
            condition = condition.andExists(selectOne()
                    .from(CARGO_FLOWS_BUSINESS_OPERATIONS)
                    .join(BUSINESS_OPERATIONS)
                        .on(BUSINESS_OPERATIONS.ID.eq(CARGO_FLOWS_BUSINESS_OPERATIONS.BUSINESS_OPERATION_ID))
                    .where(CARGO_FLOWS_BUSINESS_OPERATIONS.CARGO_FLOW_ID.eq(CARGO_FLOWS.ID)
                            .and(BUSINESS_OPERATIONS.TRANSPORTABLE.eq(searchCriteria.getTransportable()))));
        }

        return condition;
    }
}
