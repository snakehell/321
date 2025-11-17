package com.icicall.lukoil.superproject.db.transshipmentacts.actslinkage;

import com.icicall.lukoil.superproject.application.transshipmentacts.ActsDistributionInfoQuery;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.ActsDistributionInfo;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.ActsDistributionInfoSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.AvailableDistribution;
import com.icicall.lukoil.superproject.common.web.utils.NameHolder;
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

import static com.icicall.lukoil.superproject.common.utils.Constants.LINKAGE_ERROR_RATE;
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
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.calculateExpectedTailVolume;
import static com.icicall.lukoil.superproject.db.tables.Counterparties.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.transshipmentacts.LinkedNextTransshipmentActPositionsView.getLinkedNextTransshipmentActPositions;
import static com.icicall.lukoil.superproject.db.transshipmentacts.NextTransshipmentActsInfoView.buildNextActsInfo;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ROW_NUM;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.countDistinct;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.lower;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.partitionBy;
import static org.jooq.impl.DSL.rowNumber;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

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
    private static final Field<Boolean> UNAVAILABLE_HEAD_NEXT_ACTS_EXISTS
            = field("unavailable_head_next_acts_exists", Boolean.class);
    private static final Field<BigDecimal> AVAILABLE_HEAD_VALUE = field("available_head_value", BigDecimal.class);
    private static final Field<UUID> AVAILABLE_HEAD_ID = field("available_head_id", UUID.class);
    private static final Field<LocalDate> AVAILABLE_HEAD_DATE = field("available_head_date", LocalDate.class);
    private static final Field<String> AVAILABLE_HEAD_NUMBER = field("available_head_number", String.class);
    private static final Field<BigDecimal> AVAILABLE_HEAD_REMAINS = field("available_head_remains", BigDecimal.class);
    private static final Field<Boolean> AVAILABLE_HEAD_NEXT_ACTS_EXISTS =
            field("available_head_next_acts_exists", Boolean.class);
    private static final Field<BigDecimal> AVAILABLE_TAIL_VALUE = field("available_tail_value", BigDecimal.class);
    private static final Field<UUID> AVAILABLE_TAIL_ID = field("available_tail_id", UUID.class);
    private static final Field<LocalDate> AVAILABLE_TAIL_DATE = field("available_tail_date", LocalDate.class);
    private static final Field<String> AVAILABLE_TAIL_NUMBER = field("available_tail_number", String.class);
    private static final Field<Boolean> AVAILABLE_TAIL_PREVIOUS_ACTS_EXISTS
            = field("AVAILABLE_TAIL_PREVIOUS_ACTS_EXISTS", Boolean.class);
    private static final Field<BigDecimal> AVAILABLE_FOR_APPROVAL_TAIL_VALUE =
            field("AVAILABLE_FOR_APPROVAL_TAIL_VALUE", BigDecimal.class);
    private static final Field<UUID> AVAILABLE_FOR_APPROVAL_TAIL_ID
            = field("AVAILABLE_FOR_APPROVAL_TAIL_ID", UUID.class);
    private static final Field<LocalDate> AVAILABLE_FOR_APPROVAL_TAIL_DATE =
            field("AVAILABLE_FOR_APPROVAL_TAIL_DATE", LocalDate.class);
    private static final Field<String> AVAILABLE_FOR_APPROVAL_TAIL_NUMBER =
            field("AVAILABLE_FOR_APPROVAL_TAIL_NUMBER", String.class);
    private static final Field<Integer> PLAN_BATCH_ID = field("plan_batch_id", Integer.class);
    private static final Field<BigDecimal> SHIPPED_POSITIONS_VALUE =
            field("shipped_positions_value", BigDecimal.class);
    private static final Field<String> COUNTERPARTY_NAME = field("counterparty_name", String.class);
    private static final Field<BigDecimal> ROUTE_TELEGRAM_REMAINS = field("route_telegram_remains", BigDecimal.class);
    private static final Field<Boolean> IS_LAST_ACT = field("is_last_act", Boolean.class);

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
                TRANSSHIPMENT_ACTS.VALUE,
                TRANSSHIPMENT_ACTS.DATE,
                TRANSSHIPMENT_ACTS.NUMBER,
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
        val headActs = buildHeadActsCte(acts);

        // Построение CTE для актов на хвосте
        val tailActs = buildTailActsCte(acts);

        // Построение CTE для получения суммы масс утвержденных актов на голове по каждому МП.
        val routeTelegramHeadSum = buildRouteTelegramHeadSumCte(headActs);

        val cteList = List.of(acts, headActs, tailActs, routeTelegramHeadSum);

        val routeTelegramRemains = buildRouteTelegramRemains(LOSS_COEFFICIENT, routeTelegramHeadSum, tailActs);
        val distributedOnHead = buildDistributedOnHead(LOSS_COEFFICIENT, headActs);
        val distributedOnTail = buildDistributedOnTail(tailActs);
        val unavailableOnHead = buildUnavailableOnHead(headActs);
        val availableHead = buildAvailableOnHead(LOSS_COEFFICIENT, headActs);
        val availableTail = buildAvailableOnTail(tailActs);
        val availableForApprovalTail = buildAvailableForApprovalOnTail(tailActs);

        val query = jooq.create()
                .with(cteList)
                .select(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                        PLAN_BATCHES.ID,
                        coalesce(COUNTERPARTIES.SHORT_NAME, COUNTERPARTIES.NAME).as(COUNTERPARTY_NAME),
                        COUNTERPARTIES.ENGLISH_NAME,
                        LOSS_COEFFICIENT,
                        HEAD_VALUE,
                        TAIL_VALUE,
                        ROUTE_TELEGRAM_REMAINS,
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
                        UNAVAILABLE_HEAD_NEXT_ACTS_EXISTS,
                        AVAILABLE_HEAD_VALUE,
                        AVAILABLE_HEAD_ID,
                        AVAILABLE_HEAD_DATE,
                        AVAILABLE_HEAD_NUMBER,
                        AVAILABLE_HEAD_REMAINS,
                        AVAILABLE_HEAD_NEXT_ACTS_EXISTS,
                        AVAILABLE_TAIL_VALUE,
                        AVAILABLE_TAIL_ID,
                        AVAILABLE_TAIL_DATE,
                        AVAILABLE_TAIL_NUMBER,
                        AVAILABLE_TAIL_PREVIOUS_ACTS_EXISTS,
                        AVAILABLE_FOR_APPROVAL_TAIL_VALUE,
                        AVAILABLE_FOR_APPROVAL_TAIL_ID,
                        AVAILABLE_FOR_APPROVAL_TAIL_DATE,
                        AVAILABLE_FOR_APPROVAL_TAIL_NUMBER)
                .from(PLAN_BATCHES)
                .join(SHIPPING_DOCUMENTS)
                    .on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(SHIPPING_DOCUMENTS.ID))
                .leftJoin(COUNTERPARTIES)
                    .on(PLAN_BATCHES.PRODUCER_ID.eq(COUNTERPARTIES.ID))
                .outerApply(pipeTransportationValues)
                .outerApply(routeTelegramRemains)
                .outerApply(distributedOnHead)
                .outerApply(distributedOnTail)
                .outerApply(unavailableOnHead)
                .outerApply(availableHead)
                .outerApply(availableTail)
                .outerApply(availableForApprovalTail)
                .where(buildCondition(searchCriteria));

        Field<?>[] keys = {
                SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                PLAN_BATCHES.ID,
                COUNTERPARTY_NAME,
                COUNTERPARTIES.ENGLISH_NAME,
                LOSS_COEFFICIENT,
                HEAD_VALUE,
                TAIL_VALUE,
                ROUTE_TELEGRAM_REMAINS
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
                UNAVAILABLE_HEAD_NEXT_ACTS_EXISTS,
                AVAILABLE_HEAD_VALUE,
                AVAILABLE_HEAD_ID,
                AVAILABLE_HEAD_DATE,
                AVAILABLE_HEAD_NUMBER,
                AVAILABLE_HEAD_REMAINS,
                AVAILABLE_HEAD_NEXT_ACTS_EXISTS,
                AVAILABLE_TAIL_VALUE,
                AVAILABLE_TAIL_ID,
                AVAILABLE_TAIL_DATE,
                AVAILABLE_TAIL_NUMBER,
                AVAILABLE_TAIL_PREVIOUS_ACTS_EXISTS,
                AVAILABLE_FOR_APPROVAL_TAIL_VALUE,
                AVAILABLE_FOR_APPROVAL_TAIL_ID,
                AVAILABLE_FOR_APPROVAL_TAIL_DATE,
                AVAILABLE_FOR_APPROVAL_TAIL_NUMBER
        };

        return query.fetchGroups(keys, values)
                .entrySet()
                .stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }

    private CommonTableExpression<? extends Record> buildHeadActsCte(
            @NonNull CommonTableExpression<? extends Record> acts) {

        // Запрос для получения всех актов на голове с учетом их ранжирования по дате и номеру
        val rankedHeadActs = select(
                acts.field(TRANSSHIPMENT_ACTS.ID),
                rowNumber().over(partitionBy(acts.field(PLAN_BATCH_ID))
                        .orderBy(acts.field(TRANSSHIPMENT_ACTS.DATE).desc(),
                                acts.field(TRANSSHIPMENT_ACTS.NUMBER).desc())).as(ROW_NUM))
                .from(acts)
                .where(acts.field(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE).eq(ActionType.DISPATCH.name()));

        final String headActsName = "head_acts";
        return name(headActsName)
                .as(select(acts.field(TRANSSHIPMENT_ACTS.ID),
                        acts.field(TRANSSHIPMENT_ACTS.VALUE),
                        acts.field(TRANSSHIPMENT_ACTS.DATE),
                        acts.field(TRANSSHIPMENT_ACTS.NUMBER),
                        acts.field(TRANSSHIPMENT_ACTS.APPROVAL_STATUS),
                        acts.field(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE),
                        acts.field(PLAN_BATCH_ID),
                        when(rankedHeadActs.field(ROW_NUM).eq(1), true)
                                .otherwise(false).as(IS_LAST_ACT))
                        .from(acts)
                        .join(rankedHeadActs)
                            .on(rankedHeadActs.field(TRANSSHIPMENT_ACTS.ID).eq(acts.field(TRANSSHIPMENT_ACTS.ID))));
    }

    private CommonTableExpression<? extends Record> buildTailActsCte(
            @NonNull CommonTableExpression<? extends Record> acts) {

        final String tailActsName = "tail_acts";
        return name(tailActsName)
                .as(select(acts.field(TRANSSHIPMENT_ACTS.ID),
                        acts.field(TRANSSHIPMENT_ACTS.VALUE),
                        acts.field(TRANSSHIPMENT_ACTS.DATE),
                        acts.field(TRANSSHIPMENT_ACTS.NUMBER),
                        acts.field(TRANSSHIPMENT_ACTS.APPROVAL_STATUS),
                        acts.field(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE),
                        acts.field(PLAN_BATCH_ID))
                        .from(acts)
                        .where(acts.field(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE).eq(ActionType.RECEIPT.name())));
    }

    private CommonTableExpression<? extends Record> buildRouteTelegramHeadSumCte(
            @NonNull CommonTableExpression<? extends Record> headActs) {

        final String routeTelegramHeadSumName = "route_telegram_head_sum";
        return name(routeTelegramHeadSumName)
                .as(select(headActs.field(PLAN_BATCH_ID).as(PLAN_BATCH_ID),
                        sum(headActs.field(TRANSSHIPMENT_ACTS.VALUE)).as(VALUE))
                        .from(headActs)
                        .where(headActs.field(TRANSSHIPMENT_ACTS.APPROVAL_STATUS).eq(ApprovalStatus.APPROVED.name()))
                        .groupBy(headActs.field(PLAN_BATCH_ID)));
    }

    private Select<? extends Record> buildDistributedOnHead(
            @NonNull Field<BigDecimal> lossCoefficient,
            @NonNull CommonTableExpression<? extends Record> headActs) {

        val linkedNextTransshipmentActPositions = getLinkedNextTransshipmentActPositions(ACTS.ID);
        val totalActRemains = buildTotalActRemains(ACTS.ID, lossCoefficient);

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
                .outerApply(totalActRemains)
                .where(exists(linkedNextTransshipmentActPositions)
                        .and(buildHeadActsCondition(totalActRemains, true)));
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
                TRANSSHIPMENT_ACTS.NUMBER.as(UNAVAILABLE_HEAD_NUMBER),
                field(isNextActsExists(TRANSSHIPMENT_ACTS.ID)).as(UNAVAILABLE_HEAD_NEXT_ACTS_EXISTS))
                .from(TRANSSHIPMENT_ACTS)
                .join(headActs)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(headActs.field(TRANSSHIPMENT_ACTS.ID))
                            .and(headActs.field(PLAN_BATCH_ID).eq(PLAN_BATCHES.ID))
                            .and(headActs.field(TRANSSHIPMENT_ACTS.APPROVAL_STATUS).eq(ApprovalStatus.DRAFT.name())));
    }

    private Select<? extends Record> buildAvailableOnHead(
            @NonNull Field<BigDecimal> lossCoefficient,
            @NonNull CommonTableExpression<? extends Record> headActs) {

        val totalActRemains = buildTotalActRemains(ACTS.ID, lossCoefficient);

        return select(ACTS.VALUE.as(AVAILABLE_HEAD_VALUE),
                ACTS.ID.as(AVAILABLE_HEAD_ID),
                ACTS.DATE.as(AVAILABLE_HEAD_DATE),
                ACTS.NUMBER.as(AVAILABLE_HEAD_NUMBER),
                totalActRemains.field(VALUE).as(AVAILABLE_HEAD_REMAINS),
                field(isNextActsExists(ACTS.ID)).as(AVAILABLE_HEAD_NEXT_ACTS_EXISTS))
                .from(ACTS)
                .join(headActs)
                    .on(ACTS.ID.eq(headActs.field(TRANSSHIPMENT_ACTS.ID))
                            .and(headActs.field(PLAN_BATCH_ID).eq(PLAN_BATCHES.ID))
                            .and(headActs.field(TRANSSHIPMENT_ACTS.APPROVAL_STATUS)
                                    .eq(ApprovalStatus.APPROVED.name())))
                .outerApply(totalActRemains)
                .where(buildHeadActsCondition(totalActRemains, false));
    }

    private Select<? extends Record> buildAvailableOnTail(@NonNull CommonTableExpression<? extends Record> tailActs) {
        val positionsWithShipment = buildPositionsWithShipment();

        return select(TRANSSHIPMENT_ACTS.DOCUMENT_VALUE.subtract(positionsWithShipment.field(SHIPPED_POSITIONS_VALUE))
                        .as(AVAILABLE_TAIL_VALUE),
                TRANSSHIPMENT_ACTS.ID.as(AVAILABLE_TAIL_ID),
                TRANSSHIPMENT_ACTS.DATE.as(AVAILABLE_TAIL_DATE),
                TRANSSHIPMENT_ACTS.NUMBER.as(AVAILABLE_TAIL_NUMBER),
                field(isPreviousActsExists(TRANSSHIPMENT_ACTS.ID)).as(AVAILABLE_TAIL_PREVIOUS_ACTS_EXISTS))
                .from(TRANSSHIPMENT_ACTS)
                .join(tailActs)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(tailActs.field(TRANSSHIPMENT_ACTS.ID))
                            .and(tailActs.field(PLAN_BATCH_ID).eq(PLAN_BATCHES.ID))
                            .and(tailActs.field(TRANSSHIPMENT_ACTS.APPROVAL_STATUS).eq(ApprovalStatus.DRAFT.name())))
                .outerApply(positionsWithShipment)
                .where(buildAvailableTailActsCondition(positionsWithShipment, false));
    }

    private Select<? extends Record> buildAvailableForApprovalOnTail(
            @NonNull CommonTableExpression<? extends Record> tailActs) {

        val positionsWithShipment = buildPositionsWithShipment();

        return select(positionsWithShipment.field(SHIPPED_POSITIONS_VALUE).as(AVAILABLE_FOR_APPROVAL_TAIL_VALUE),
                TRANSSHIPMENT_ACTS.ID.as(AVAILABLE_FOR_APPROVAL_TAIL_ID),
                TRANSSHIPMENT_ACTS.DATE.as(AVAILABLE_FOR_APPROVAL_TAIL_DATE),
                TRANSSHIPMENT_ACTS.NUMBER.as(AVAILABLE_FOR_APPROVAL_TAIL_NUMBER))
                .from(TRANSSHIPMENT_ACTS)
                .join(tailActs)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(tailActs.field(TRANSSHIPMENT_ACTS.ID))
                            .and(tailActs.field(PLAN_BATCH_ID).eq(PLAN_BATCHES.ID))
                            .and(tailActs.field(TRANSSHIPMENT_ACTS.APPROVAL_STATUS).eq(ApprovalStatus.DRAFT.name())))
                .outerApply(positionsWithShipment)
                .where(buildAvailableTailActsCondition(positionsWithShipment, true));
    }

    private Select<? extends Record> buildPositionsWithShipment() {
        return select(coalesce(sum(TRANSSHIPMENT_ACT_POSITIONS.VALUE), BigDecimal.ZERO).as(SHIPPED_POSITIONS_VALUE))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.isNotNull())
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()));
    }

    /**
     * Построение условия для запроса актов на голове. <br>
     * @param totalActRemains - остаток акта.
     * @param isDistributed - если @code{true} - "Распределено", иначе @code{false} - "Доступно к распределению".
     */
    private Condition buildHeadActsCondition(@NonNull Select<? extends Record> totalActRemains,
                                             boolean isDistributed) {

        if (isDistributed) {
            return ROUTE_TELEGRAM_REMAINS.le(LINKAGE_ERROR_RATE)
                    .or(totalActRemains.field(VALUE).le(LINKAGE_ERROR_RATE)
                            .and(IS_LAST_ACT.isFalse()));
        } else {
            return ROUTE_TELEGRAM_REMAINS.gt(LINKAGE_ERROR_RATE)
                    .and(totalActRemains.field(VALUE).gt(LINKAGE_ERROR_RATE).or(IS_LAST_ACT.isTrue()));
        }
    }

    /**
     * Построение условия для запроса доступных актов на хвосте. <br>
     * @param positionsWithShipment - распределенные позиции.
     * @param availableForApproval - если @code{true} - "Доступно к утверждению",
     *                               иначе @code{false} - "Доступно к распределению".
     */
    private Condition buildAvailableTailActsCondition(@NonNull Select<? extends Record> positionsWithShipment,
                                                      boolean availableForApproval) {

        Field<BigDecimal> difference = TRANSSHIPMENT_ACTS.DOCUMENT_VALUE
                .subtract(positionsWithShipment.field(SHIPPED_POSITIONS_VALUE));

        return availableForApproval
                ? difference.eq(BigDecimal.ZERO)
                : difference.ne(BigDecimal.ZERO);
    }

    /**
     * Остаток к распределению акта.
     */
    private Select<? extends Record> buildTotalActRemains(@NonNull Field<UUID> actId,
                                                          @NonNull Field<BigDecimal> lossCoefficient) {

        // Сумма масс позиций следующих актов с текущим актом в роли предыдущего плеча
        val nextActsInfo = buildNextActsInfo();

        return jooq.create()
                .select(calculateExpectedTailVolume(TRANSSHIPMENT_ACTS.VALUE, lossCoefficient)
                                .subtract(nextActsInfo.field(VALUE)).as(VALUE))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .outerApply(nextActsInfo)
                .where(TRANSSHIPMENT_ACTS.ID.eq(actId));
    }

    /**
     * Остаток к распределению МП.
     */
    private Select<? extends Record> buildRouteTelegramRemains(
            @NonNull Field<BigDecimal> lossCoefficient,
            @NonNull CommonTableExpression<? extends Record> routeTelegramHeadSum,
            @NonNull CommonTableExpression<? extends Record> tailActs) {

        // Сумма не удаленных позиций актов на хвосте с не пустым полем Номер документа предыдущего плеча и этим МП
        val distributedRouteTelegramValue =
                select(coalesce(sum(TRANSSHIPMENT_ACT_POSITIONS.VALUE), BigDecimal.ZERO).as(VALUE))
                        .from(tailActs)
                        .join(TRANSSHIPMENT_ACTS)
                            .on(tailActs.field(TRANSSHIPMENT_ACTS.ID).eq(TRANSSHIPMENT_ACTS.ID))
                        .join(TRANSSHIPMENT_ACT_POSITIONS)
                            .on(TRANSSHIPMENT_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID))
                        .where(tailActs.field(PLAN_BATCH_ID).eq(PLAN_BATCHES.ID)
                                .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                                .and(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.isNotNull()));

        return select(
                calculateExpectedTailVolume(routeTelegramHeadSum.field(VALUE), lossCoefficient)
                        .subtract(distributedRouteTelegramValue.field(VALUE))
                        .as(ROUTE_TELEGRAM_REMAINS))
                .from(routeTelegramHeadSum)
                .outerApply(distributedRouteTelegramValue)
                .where(routeTelegramHeadSum.field(PLAN_BATCH_ID).eq(PLAN_BATCHES.ID));
    }

    private Condition isNextActsExists(@NonNull Field<UUID> actId) {
        return exists(selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(actId)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())));
    }

    private Condition isPreviousActsExists(@NonNull Field<UUID> actId) {
        return exists(selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(actId)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.isNotNull())
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())));
    }

    private Condition buildCondition(@NonNull ActsDistributionInfoSearchCriteria searchCriteria) {
        Condition condition = PLAN_BATCHES.CARGO_TYPE.eq(CargoType.OIL_PRODUCT.name())
                .and(PLAN_BATCHES.SHIPPING_PERIOD.eq(searchCriteria.getShippingPeriod().atDay(1)))
                .and(PLAN_BATCHES.DELETED.isFalse());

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

        if (!CollectionUtils.isEmpty(searchCriteria.getPlanBatchIds())) {
            condition = condition.and(PLAN_BATCHES.ID.in(searchCriteria.getPlanBatchIds()));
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
                key.get(PLAN_BATCHES.ID),
                new NameHolder(key.get(COUNTERPARTY_NAME), key.get(COUNTERPARTIES.ENGLISH_NAME)),
                key.get(LOSS_COEFFICIENT),
                key.get(HEAD_VALUE),
                key.get(TAIL_VALUE),
                key.get(ROUTE_TELEGRAM_REMAINS),
                distribution.get(DistributionType.DISTRIBUTED_HEAD),
                distribution.get(DistributionType.DISTRIBUTED_TAIL),
                distribution.get(DistributionType.UNAVAILABLE_HEAD),
                distribution.get(DistributionType.AVAILABLE_HEAD),
                distribution.get(DistributionType.AVAILABLE_TAIL),
                distribution.get(DistributionType.AVAILABLE_FOR_APPROVAL_TAIL));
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
                        row.get(DISTRIBUTED_TAIL_VALUE),
                        null,
                        null,
                        null);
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
                        row.get(DISTRIBUTED_HEAD_VALUE),
                        null,
                        null,
                        null);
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
                        row.get(UNAVAILABLE_HEAD_VALUE),
                        null,
                        null,
                        row.get(UNAVAILABLE_HEAD_NEXT_ACTS_EXISTS));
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
                        row.get(AVAILABLE_HEAD_VALUE),
                        row.get(AVAILABLE_HEAD_REMAINS),
                        null,
                        row.get(AVAILABLE_HEAD_NEXT_ACTS_EXISTS));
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
                        row.get(AVAILABLE_TAIL_VALUE),
                        null,
                        row.get(AVAILABLE_TAIL_PREVIOUS_ACTS_EXISTS),
                        null);
            }
        },

        /**
         * Доступно к утверждению на хвосте.
         */
        AVAILABLE_FOR_APPROVAL_TAIL {
            @Override
            protected AvailableDistribution convert(Record row) {
                return DistributionType.buildDistribution(row.get(AVAILABLE_FOR_APPROVAL_TAIL_ID),
                        row.get(AVAILABLE_FOR_APPROVAL_TAIL_DATE),
                        row.get(AVAILABLE_FOR_APPROVAL_TAIL_NUMBER),
                        row.get(AVAILABLE_FOR_APPROVAL_TAIL_VALUE),
                        null,
                        null,
                        null);
            }
        };

        protected abstract AvailableDistribution convert(Record row);

        private static AvailableDistribution buildDistribution(UUID actId,
                                                               LocalDate date,
                                                               String number,
                                                               BigDecimal volume,
                                                               BigDecimal actRemains,
                                                               Boolean previousActsExists,
                                                               Boolean nextActsExists) {
            if (actId == null) {
                return null;
            }

            return AvailableDistribution.builder()
                    .actId(actId)
                    .date(date)
                    .number(number)
                    .volume(volume)
                    .actRemains(actRemains)
                    .previousActsExists(previousActsExists)
                    .nextActsExists(nextActsExists)
                    .build();
        }
    }
}
