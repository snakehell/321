package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.ActsDistributionInfoQuery;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.ActsDistributionInfo;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.ActsDistributionInfoSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.AvailableDistribution;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActs;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.CommonTableExpression;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Result;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.utils.Constants.HUNDRED;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.HEAD_VALUE;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.LOSS_COEFFICIENT;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.TAIL_VALUE;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.buildPipeTransportationValues;
import static com.icicall.lukoil.superproject.db.tables.Counterparties.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.transshipmentacts.LinkedNextTransshipmentActPositionsView.getLinkedNextTransshipmentActPositions;
import static com.icicall.lukoil.superproject.db.transshipmentacts.NextTransshipmentActsInfoView.buildNextActsInfo;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static org.jooq.impl.DSL.cast;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.countDistinct;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.lower;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.nullif;
import static org.jooq.impl.DSL.round;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.sum;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ActsDistributionInfoQueryImpl implements ActsDistributionInfoQuery {
    private static final Field<BigDecimal> DISTRIBUTED_HEAD_VALUE = field("distributed_head_value", BigDecimal.class);
    private static final Field<UUID> DISTRIBUTED_HEAD_ID = field("distributed_head_id", UUID.class);
    private static final Field<LocalDate> DISTRIBUTED_HEAD_DATE = field("distributed_head_date", LocalDate.class);
    private static final Field<String> DISTRIBUTED_HEAD_NUMBER = field("distributed_head_number", String.class);
    private static final Field<BigDecimal> DISTRIBUTED_TAIL_VALUE = field("distributed_tail_value", BigDecimal.class);
    private static final Field<UUID> DISTRIBUTED_TAIL_ID = field("distributed_tail_id", UUID.class);
    private static final Field<LocalDate> DISTRIBUTED_TAIL_DATE = field("distributed_tail_date", LocalDate.class);
    private static final Field<String> DISTRIBUTED_TAIL_NUMBER = field("distributed_tail_number", String.class);
    private static final Field<BigDecimal> UNAVAILABLE_HEAD_VALUE = field("unavailable_head_value", BigDecimal.class);
    private static final Field<UUID> UNAVAILABLE_HEAD_ID = field("unavailable_head_id", UUID.class);
    private static final Field<LocalDate> UNAVAILABLE_HEAD_DATE = field("unavailable_head_date", LocalDate.class);
    private static final Field<String> UNAVAILABLE_HEAD_NUMBER = field("unavailable_head_number", String.class);
    private static final Field<BigDecimal> AVAILABLE_HEAD_VALUE = field("available_head_value", BigDecimal.class);
    private static final Field<UUID> AVAILABLE_HEAD_ID = field("available_head_id", UUID.class);
    private static final Field<LocalDate> AVAILABLE_HEAD_DATE = field("available_head_date", LocalDate.class);
    private static final Field<String> AVAILABLE_HEAD_NUMBER = field("available_head_number", String.class);
    private static final Field<BigDecimal> AVAILABLE_TAIL_VALUE = field("available_tail_value", BigDecimal.class);
    private static final Field<UUID> AVAILABLE_TAIL_ID = field("available_tail_id", UUID.class);
    private static final Field<LocalDate> AVAILABLE_TAIL_DATE = field("available_tail_date", LocalDate.class);
    private static final Field<String> AVAILABLE_TAIL_NUMBER = field("available_tail_number", String.class);
    private static final Field<Integer> PLAN_BATCH_ID = field("plan_batch_id", Integer.class);
    private static final Field<BigDecimal> SHIPPED_POSITIONS_VALUE =
            field("shipped_positions_value", BigDecimal.class);
    private static final Field<String> COUNTERPARTY_NAME = field("counterparty_name", String.class);

    private static final TransshipmentActs ACTS = TRANSSHIPMENT_ACTS.as("acts");

    Jooq jooq;

    @Override
    public List<ActsDistributionInfo> perform(@NonNull ActsDistributionInfoSearchCriteria searchCriteria) {
        val pipeTransportationValues = buildPipeTransportationValues(SHIPPING_DOCUMENTS.ID);

        YearMonth month = searchCriteria.getShippingPeriod();
        LocalDate startDate = month.minusMonths(1).atDay(1);
        LocalDate endDate = month.plusMonths(1).atEndOfMonth();

        // CTE для получения актов по трубе с типом груза нефтепродукты и датой между первым днем прошлого
        // и последним днем следующего месяца, у которых во всех неудаленных позициях указана одна плановая партия.
        // Используется для выноса фильтрации актов на более общий уровень и сокращения вычислений в подзапросах.
        final String actsName = "acts";
        val acts = name(actsName)
                .as(select(
                TRANSSHIPMENT_ACTS.ID,
                TRANSSHIPMENT_ACTS.APPROVAL_STATUS,
                TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE,
                        field(select(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID)
                                .from(TRANSSHIPMENT_ACT_POSITIONS)
                                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()))
                                .limit(1)).as(PLAN_BATCH_ID))
                .from(TRANSSHIPMENT_ACTS)
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .where(TRANSSHIPMENT_ACTS.DATE.between(startDate, endDate)
                        .and(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(CargoType.OIL_PRODUCT.name()))
                        .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.PIPE))
                        .and(notExists(selectOne()
                                .from(TRANSSHIPMENT_ACT_POSITIONS)
                                .where(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                                        .and(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                                        .and(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.isNull()))))
                        .and(select(countDistinct(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID))
                                .from(TRANSSHIPMENT_ACT_POSITIONS)
                                .where(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                                        .and(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)))
                                .asField().eq(1))));

        // Построение CTE для актов на голове
        final String headActsName = "head_acts";
        val headActs = buildActsCte(headActsName, acts, ActionType.DISPATCH);

        // Построение CTE для актов на хвосте
        final String tailActsName = "tail_acts";
        val tailActs = buildActsCte(tailActsName, acts, ActionType.RECEIPT);

        val actValues = List.of(acts, headActs, tailActs);

        val distributedOnHead = buildDistributedOnHead(LOSS_COEFFICIENT, headActs);
        val distributedOnTail = buildDistributedOnTail(tailActs);
        val unavailableOnHead = buildUnavailableOnHead(headActs);
        val availableHead = buildAvailableOnHead(LOSS_COEFFICIENT, headActs);
        val availableTail = buildAvailableOnTail(tailActs);

        val query = jooq.create()
                .with(actValues)
                .select(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                        coalesce(COUNTERPARTIES.SHORT_NAME, COUNTERPARTIES.NAME).as(COUNTERPARTY_NAME),
                        LOSS_COEFFICIENT,
                        HEAD_VALUE,
                        TAIL_VALUE,
                        DISTRIBUTED_HEAD_ID,
                        DISTRIBUTED_HEAD_DATE,
                        DISTRIBUTED_HEAD_NUMBER,
                        DISTRIBUTED_HEAD_VALUE,
                        DISTRIBUTED_TAIL_VALUE,
                        DISTRIBUTED_TAIL_ID,
                        DISTRIBUTED_TAIL_NUMBER,
                        UNAVAILABLE_HEAD_VALUE,
                        DISTRIBUTED_TAIL_DATE,
                        UNAVAILABLE_HEAD_ID,
                        UNAVAILABLE_HEAD_DATE,
                        UNAVAILABLE_HEAD_NUMBER,
                        AVAILABLE_HEAD_VALUE,
                        AVAILABLE_HEAD_ID,
                        AVAILABLE_HEAD_DATE,
                        AVAILABLE_HEAD_NUMBER,
                        AVAILABLE_TAIL_VALUE,
                        AVAILABLE_TAIL_ID,
                        AVAILABLE_TAIL_DATE,
                        AVAILABLE_TAIL_NUMBER)
                .from(PLAN_BATCHES)
                .join(SHIPPING_DOCUMENTS)
                    .on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(SHIPPING_DOCUMENTS.ID))
                .leftJoin(COUNTERPARTIES)
                    .on(PLAN_BATCHES.PRODUCER_ID.eq(COUNTERPARTIES.ID))
                .outerApply(pipeTransportationValues)
                .outerApply(distributedOnHead)
                .outerApply(distributedOnTail)
                .outerApply(unavailableOnHead)
                .outerApply(availableHead)
                .outerApply(availableTail)
                .where(buildCondition(searchCriteria));

        Field<?>[] keys = {
                SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                COUNTERPARTY_NAME,
                LOSS_COEFFICIENT,
                HEAD_VALUE,
                TAIL_VALUE
        };

        Field<?>[] values = {
                DISTRIBUTED_HEAD_ID,
                DISTRIBUTED_HEAD_DATE,
                DISTRIBUTED_HEAD_NUMBER,
                DISTRIBUTED_HEAD_VALUE,
                DISTRIBUTED_TAIL_ID,
                DISTRIBUTED_TAIL_DATE,
                DISTRIBUTED_TAIL_NUMBER,
                DISTRIBUTED_TAIL_VALUE,
                UNAVAILABLE_HEAD_VALUE,
                UNAVAILABLE_HEAD_ID,
                UNAVAILABLE_HEAD_DATE,
                UNAVAILABLE_HEAD_NUMBER,
                AVAILABLE_HEAD_VALUE,
                AVAILABLE_HEAD_ID,
                AVAILABLE_HEAD_DATE,
                AVAILABLE_HEAD_NUMBER,
                AVAILABLE_TAIL_VALUE,
                AVAILABLE_TAIL_ID,
                AVAILABLE_TAIL_DATE,
                AVAILABLE_TAIL_NUMBER
        };

        return query.fetchGroups(keys, values)
                .entrySet()
                .stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }

    private CommonTableExpression<? extends Record> buildActsCte(@NonNull String cteName,
                                                                 @NonNull CommonTableExpression<? extends Record> acts,
                                                                 @NotNull ActionType actionType) {
        return name(cteName)
                .as(select(acts.field(TRANSSHIPMENT_ACTS.ID),
                        acts.field(TRANSSHIPMENT_ACTS.APPROVAL_STATUS),
                        acts.field(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE),
                        acts.field(PLAN_BATCH_ID))
                        .from(acts)
                        .where(acts.field(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE).eq(actionType.name())));
    }

    private Select<? extends Record> buildDistributedOnHead(@NonNull Field<BigDecimal> lossCoefficient,
                                                            @NonNull CommonTableExpression<? extends Record> headActs) {
        val linkedNextTransshipmentActPositions = getLinkedNextTransshipmentActPositions(ACTS.ID);

        return select(ACTS.VALUE.as(DISTRIBUTED_HEAD_VALUE),
                ACTS.ID.as(DISTRIBUTED_HEAD_ID),
                ACTS.DATE.as(DISTRIBUTED_HEAD_DATE),
                ACTS.NUMBER.as(DISTRIBUTED_HEAD_NUMBER))
                .from(ACTS)
                .join(headActs)
                    .on(ACTS.ID.eq(headActs.field(TRANSSHIPMENT_ACTS.ID))
                            .and(headActs.field(PLAN_BATCH_ID).eq(PLAN_BATCHES.ID))
                            .and(headActs.field(TRANSSHIPMENT_ACTS.APPROVAL_STATUS)
                                    .eq(ApprovalStatus.APPROVED.name())))
                .where(exists(linkedNextTransshipmentActPositions)
                        .and(buildHeadActsCondition(lossCoefficient, true)));
    }

    private Select<? extends Record> buildDistributedOnTail(@NonNull CommonTableExpression<? extends Record> tailActs) {
        return select(TRANSSHIPMENT_ACTS.VALUE.as(DISTRIBUTED_TAIL_VALUE),
                TRANSSHIPMENT_ACTS.ID.as(DISTRIBUTED_TAIL_ID),
                TRANSSHIPMENT_ACTS.DATE.as(DISTRIBUTED_TAIL_DATE),
                TRANSSHIPMENT_ACTS.NUMBER.as(DISTRIBUTED_TAIL_NUMBER))
                .from(TRANSSHIPMENT_ACTS)
                .join(tailActs)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(tailActs.field(TRANSSHIPMENT_ACTS.ID))
                            .and(tailActs.field(PLAN_BATCH_ID).eq(PLAN_BATCHES.ID))
                            .and(tailActs.field(TRANSSHIPMENT_ACTS.APPROVAL_STATUS)
                                    .eq(ApprovalStatus.APPROVED.name())));
    }

    private Select<? extends Record> buildUnavailableOnHead(@NonNull CommonTableExpression<? extends Record> headActs) {
        return select(TRANSSHIPMENT_ACTS.VALUE.as(UNAVAILABLE_HEAD_VALUE),
                TRANSSHIPMENT_ACTS.ID.as(UNAVAILABLE_HEAD_ID),
                TRANSSHIPMENT_ACTS.DATE.as(UNAVAILABLE_HEAD_DATE),
                TRANSSHIPMENT_ACTS.NUMBER.as(UNAVAILABLE_HEAD_NUMBER))
                .from(TRANSSHIPMENT_ACTS)
                .join(headActs)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(headActs.field(TRANSSHIPMENT_ACTS.ID))
                            .and(headActs.field(PLAN_BATCH_ID).eq(PLAN_BATCHES.ID))
                            .and(headActs.field(TRANSSHIPMENT_ACTS.APPROVAL_STATUS).eq(ApprovalStatus.DRAFT.name())));
    }

    private Select<? extends Record> buildAvailableOnHead(@NonNull Field<BigDecimal> lossCoefficient,
                                                          @NonNull CommonTableExpression<? extends Record> headActs) {
        return select(ACTS.VALUE.as(AVAILABLE_HEAD_VALUE),
                ACTS.ID.as(AVAILABLE_HEAD_ID),
                ACTS.DATE.as(AVAILABLE_HEAD_DATE),
                ACTS.NUMBER.as(AVAILABLE_HEAD_NUMBER))
                .from(ACTS)
                .join(headActs)
                    .on(ACTS.ID.eq(headActs.field(TRANSSHIPMENT_ACTS.ID))
                            .and(headActs.field(PLAN_BATCH_ID).eq(PLAN_BATCHES.ID))
                            .and(headActs.field(TRANSSHIPMENT_ACTS.APPROVAL_STATUS)
                                    .eq(ApprovalStatus.APPROVED.name())))
                .where(buildHeadActsCondition(lossCoefficient, false));
    }

    private Select<? extends Record> buildAvailableOnTail(@NonNull CommonTableExpression<? extends Record> tailActs) {
        val positionsWithShipment = buildPositionsWithShipment();

        return select(nullif(TRANSSHIPMENT_ACTS.DOCUMENT_VALUE
                        .subtract(positionsWithShipment.field(SHIPPED_POSITIONS_VALUE)), BigDecimal.ZERO)
                        .as(AVAILABLE_TAIL_VALUE),
                TRANSSHIPMENT_ACTS.ID.as(AVAILABLE_TAIL_ID),
                TRANSSHIPMENT_ACTS.DATE.as(AVAILABLE_TAIL_DATE),
                TRANSSHIPMENT_ACTS.NUMBER.as(AVAILABLE_TAIL_NUMBER))
                .from(TRANSSHIPMENT_ACTS)
                .join(tailActs)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(tailActs.field(TRANSSHIPMENT_ACTS.ID))
                            .and(tailActs.field(PLAN_BATCH_ID).eq(PLAN_BATCHES.ID))
                            .and(tailActs.field(TRANSSHIPMENT_ACTS.APPROVAL_STATUS).eq(ApprovalStatus.DRAFT.name())))
                .outerApply(positionsWithShipment);
    }

    private Select<? extends Record> buildPositionsWithShipment() {
        return select(coalesce(sum(TRANSSHIPMENT_ACT_POSITIONS.VALUE), BigDecimal.ZERO).as(SHIPPED_POSITIONS_VALUE))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.isNotNull())
                        .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.isNull())
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()));
    }

    /**
     * Построение условия для запроса актов на голове. <br>
     * В случае "Распределено" строим условие: у акта нет ни одной позиции с остатком >= 1
     * или сумма всех остатков <= 0. <br>
     * В случае "Доступно к распределению": у акта есть хотя бы одна позиция с остатком >=1
     * и суммой всех остатков > 0.
     * @param lossCoefficient - коэффициент потерь.
     * @param isDistributed - если @code{true} - "Распределено", иначе @code{false} - "Доступно к распределению".
     */
    private Condition buildHeadActsCondition(@NotNull Field<BigDecimal> lossCoefficient,
                                             boolean isDistributed) {
        val expectedTailVolume = calculateExpectedTailVolume(lossCoefficient);

        // Сумма масс позиций следующих актов с той же отгрузкой и текущим актом в роли предыдущего плеча
        val nextActsInfo = buildNextActsInfo(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID);

        val positionRemainsQuery = select(
                expectedTailVolume.subtract(nextActsInfo.field(VALUE)).as(VALUE))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .outerApply(nextActsInfo)
                .where(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                        .and(TRANSSHIPMENT_ACTS.ID.eq(ACTS.ID)));

        // Получение позиций на голове с остатком к распределению >= 1
        val positionWithRemains = selectOne()
                .from(positionRemainsQuery)
                .where(VALUE.ge(BigDecimal.ONE));

        // Сумма всех остатков к распределению на голове
        val totalActRemains = select(sum(VALUE))
                .from(positionRemainsQuery)
                .asField();

        return isDistributed
                ? notExists(positionWithRemains).or(totalActRemains.le(BigDecimal.ZERO))
                : exists(positionWithRemains).and(totalActRemains.gt(BigDecimal.ZERO));
    }

    /**
     * Метод считает ожидаемое значение объема на "хвосте".
     * Формула: Объем позиции * (100 - Коэффициент потерь) / 100
     * @param  lossCoefficient Коэффициент потерь
     * @return Ожидаемое значение объема на "хвосте"
     */
    private Field<BigDecimal> calculateExpectedTailVolume(Field<BigDecimal> lossCoefficient) {
        return round(TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(
                (cast(HUNDRED, BigDecimal.class).subtract(lossCoefficient)))
                .divide(100), 3);
    }

    private Condition buildCondition(@NonNull ActsDistributionInfoSearchCriteria searchCriteria) {
        Condition condition = PLAN_BATCHES.CARGO_TYPE.eq(CargoType.OIL_PRODUCT.name())
                .and(PLAN_BATCHES.SHIPPING_PERIOD.eq(searchCriteria.getShippingPeriod().atDay(1)));

        if (!CollectionUtils.isEmpty(searchCriteria.getRouteTelegrams())) {
            val routeTelegramsFilter = searchCriteria.getRouteTelegrams();
            if (routeTelegramsFilter.size() == 1) {
                val routeTelegramTemplate = QueryUtils.getPatternToLikeCondition(routeTelegramsFilter.get(0).trim());
                condition = condition.and(
                        SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER.likeIgnoreCase(routeTelegramTemplate));
            } else {
                val routeTelegrams = routeTelegramsFilter.stream()
                        .map(s -> s.trim().toLowerCase())
                        .distinct()
                        .collect(Collectors.toList());
                condition = condition.and(lower(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER).in(routeTelegrams));
            }
        } else {
            condition = condition.and(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER.isNotNull());
        }

        return condition;
    }

    private ActsDistributionInfo convert(Map.Entry<Record, Result<Record>> row) {
        Record key = row.getKey();
        EnumMap<DistributionType, List<AvailableDistribution>> distribution = new EnumMap<>(DistributionType.class);

        Arrays.stream(DistributionType.values())
                .forEach(distributionType -> distribution.put(distributionType, row.getValue()
                        .stream()
                        .map(distributionType::convert)
                        .filter(Objects::nonNull)
                        .distinct()
                        .collect(Collectors.toList())));

        return new ActsDistributionInfo(key.get(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER),
                key.get(COUNTERPARTY_NAME),
                key.get(LOSS_COEFFICIENT),
                key.get(HEAD_VALUE),
                key.get(TAIL_VALUE),
                distribution.get(DistributionType.DISTRIBUTED_HEAD),
                distribution.get(DistributionType.DISTRIBUTED_TAIL),
                distribution.get(DistributionType.UNAVAILABLE_HEAD),
                distribution.get(DistributionType.AVAILABLE_HEAD),
                distribution.get(DistributionType.AVAILABLE_TAIL));
    }

    private enum DistributionType {

        /**
         * Распределено на хвосте.
         */
        DISTRIBUTED_TAIL {
            @Override
            protected AvailableDistribution convert(Record row) {
                return DistributionType.buildDistribution(row.get(DISTRIBUTED_TAIL_ID),
                        row.get(DISTRIBUTED_TAIL_DATE),
                        row.get(DISTRIBUTED_TAIL_NUMBER),
                        row.get(DISTRIBUTED_TAIL_VALUE));
            }
        },

        /**
         * Распределено на голове.
         */
        DISTRIBUTED_HEAD {
            @Override
            protected AvailableDistribution convert(Record row) {
                return DistributionType.buildDistribution(row.get(DISTRIBUTED_HEAD_ID),
                        row.get(DISTRIBUTED_HEAD_DATE),
                        row.get(DISTRIBUTED_HEAD_NUMBER),
                        row.get(DISTRIBUTED_HEAD_VALUE));
            }
        },

        /**
         * Недоступно к распределению на голове.
         */
        UNAVAILABLE_HEAD {
            @Override
            protected AvailableDistribution convert(Record row) {
                return DistributionType.buildDistribution(row.get(UNAVAILABLE_HEAD_ID),
                        row.get(UNAVAILABLE_HEAD_DATE),
                        row.get(UNAVAILABLE_HEAD_NUMBER),
                        row.get(UNAVAILABLE_HEAD_VALUE));
            }
        },

        /**
         * Доступно к распределению на голове.
         */
        AVAILABLE_HEAD {
            @Override
            protected AvailableDistribution convert(Record row) {
                return DistributionType.buildDistribution(row.get(AVAILABLE_HEAD_ID),
                        row.get(AVAILABLE_HEAD_DATE),
                        row.get(AVAILABLE_HEAD_NUMBER),
                        row.get(AVAILABLE_HEAD_VALUE));
            }
        },

        /**
         * Доступно к распределению на хвосте.
         */
        AVAILABLE_TAIL {
            @Override
            protected AvailableDistribution convert(Record row) {
                return DistributionType.buildDistribution(row.get(AVAILABLE_TAIL_ID),
                        row.get(AVAILABLE_TAIL_DATE),
                        row.get(AVAILABLE_TAIL_NUMBER),
                        row.get(AVAILABLE_TAIL_VALUE));
            }
        };

        protected abstract AvailableDistribution convert(Record row);

        private static AvailableDistribution buildDistribution(UUID actId,
                                                               LocalDate date,
                                                               String number,
                                                               BigDecimal volume) {
            if (actId == null || volume == null) {
                return null;
            }

            return AvailableDistribution.builder()
                    .actId(actId)
                    .date(date)
                    .number(number)
                    .volume(volume)
                    .build();
        }
    }
}
