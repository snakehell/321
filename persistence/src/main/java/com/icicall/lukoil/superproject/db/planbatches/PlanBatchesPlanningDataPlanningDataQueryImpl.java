package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchesPlanningDataQuery;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchPlanningDataDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.collections.CollectionUtils;
import org.jooq.Condition;
import org.jooq.Field;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.buildPipeTransportationValues;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.field;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchesPlanningDataPlanningDataQueryImpl implements PlanBatchesPlanningDataQuery {

    public static final Field<BigDecimal> HEAD_VALUE = field("head_value", BigDecimal.class);

    Jooq jooq;

    @Override
    public List<PlanBatchPlanningDataDto> perform(@NonNull YearMonth period,
                                                  @NonNull Collection<RouteNodeDto> departurePoints,
                                                  @NonNull Collection<CounterpartyDto> producers,
                                                  @NonNull String username) {
        val availableMtrClasses = getAvailableMtrClassesExpression(username);
        val pipeTransportationValues = buildPipeTransportationValues(SHIPPING_DOCUMENTS.ID);

        var query = jooq.create()
                .withRecursive(availableMtrClasses)
                .select(PLAN_BATCHES.ID,
                        pipeTransportationValues.field(HEAD_VALUE),
                        PLAN_BATCHES.PRODUCER_ID,
                        PLAN_BATCHES.DEPARTURE_POINT_ID)
                .from(PLAN_BATCHES)
                .join(MATERIAL_TECHNICAL_RESOURCES).on(PLAN_BATCHES.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .leftJoin(SHIPPING_DOCUMENTS).on(SHIPPING_DOCUMENTS.ID.eq(PLAN_BATCHES.SHIPPING_DOCUMENT_ID))
                .leftJoin(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .outerApply(pipeTransportationValues)
                .where(buildCondition(period, departurePoints, producers, username));

        return query.fetch(r -> {
            CounterpartyDto producer = CounterpartyDto.builder()
                    .id(r.get(PLAN_BATCHES.PRODUCER_ID))
                    .build();

            RouteNodeDto departureRouteNode = RouteNodeDto.builder()
                    .id(r.get(PLAN_BATCHES.DEPARTURE_POINT_ID))
                    .build();

            return new PlanBatchPlanningDataDto(
                    r.get(PLAN_BATCHES.ID),
                    r.get(pipeTransportationValues.field(HEAD_VALUE)),
                    producer,
                    departureRouteNode);
        });
    }

    private Condition buildCondition(@NonNull YearMonth period,
                                     @NonNull Collection<RouteNodeDto> departurePoints,
                                     @NonNull Collection<CounterpartyDto> producers,
                                     @NonNull String username) {
        Condition condition = PLAN_BATCHES.SHIPPING_PERIOD.eq(period.atDay(1))
                .and(PLAN_BATCHES.DELETED.isFalse());

        if (!CollectionUtils.isEmpty(departurePoints)) {
            List<UUID> departurePointsIds = departurePoints
                    .stream()
                    .map(RouteNodeDto::getId)
                    .collect(Collectors.toList());

            condition = condition.and(PLAN_BATCHES.DEPARTURE_POINT_ID.in(departurePointsIds));
        }

        if (!CollectionUtils.isEmpty(producers)) {
            List<UUID> departurePointsIds = departurePoints
                    .stream()
                    .map(RouteNodeDto::getId)
                    .collect(Collectors.toList());

            condition = condition.and(PLAN_BATCHES.DEPARTURE_POINT_ID.in(departurePointsIds));
        }

        if (StringUtils.hasText(username)) {
            val producerRestriction = buildUserRestrictionCondition(username,
                    PLAN_BATCHES.PRODUCER_ID,
                    UUID.class,
                    UserRestrictionType.PRODUCER);

            condition = condition.and(producerRestriction);
        }

        return condition;
    }
}
