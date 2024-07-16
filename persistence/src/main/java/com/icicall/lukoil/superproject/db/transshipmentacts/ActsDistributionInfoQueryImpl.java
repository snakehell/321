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
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Result;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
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
import static com.icicall.lukoil.superproject.db.transshipmentacts.LinkedNextTransshipmentActPositionsView.getLinkedNextTransshipmentActPositions;
import static com.icicall.lukoil.superproject.db.transshipmentacts.NextTransshipmentActsInfoView.buildNextActsInfo;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static java.util.stream.Collectors.toList;
import static org.jooq.impl.DSL.cast;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.lower;
import static org.jooq.impl.DSL.nullif;
import static org.jooq.impl.DSL.round;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectCount;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.sum;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ActsDistributionInfoQueryImpl implements ActsDistributionInfoQuery {
    private static final Field<BigDecimal> HEAD_DISTRIBUTED = field("head_distributed", BigDecimal.class);
    private static final Field<BigDecimal> TAIL_DISTRIBUTED = field("tail_distributed", BigDecimal.class);
    private static final Field<BigDecimal> UNAVAILABLE_HEAD_DISTRIBUTION =
            field("unavailable_head_distribution", BigDecimal.class);
    private static final Field<BigDecimal> AVAILABLE_HEAD_DISTRIBUTION =
            field("available_head_distribution", BigDecimal.class);
    private static final Field<UUID> HEAD_DISTRIBUTION_ACT_ID =
            field("head_distribution_act_id", UUID.class);
    private static final Field<BigDecimal> AVAILABLE_TAIL_DISTRIBUTION =
            field("available_tail_distribution", BigDecimal.class);
    private static final Field<UUID> TAIL_DISTRIBUTION_ACT_ID =
            field("tail_distribution_act_id", UUID.class);
    private static final Field<BigDecimal> SHIPPED_POSITIONS_VALUE =
            field("shipped_positions_value", BigDecimal.class);
    private static final Field<String> COUNTERPARTY_NAME = field("counterparty_name", String.class);
    private static final BigDecimal errorRate = BigDecimal.valueOf(0.001);

    Jooq jooq;

    @Override
    public List<ActsDistributionInfo> perform(@NonNull ActsDistributionInfoSearchCriteria searchCriteria) {
        val pipeTransportationValues = buildPipeTransportationValues(SHIPPING_DOCUMENTS.ID);

        val distributedOnHead = buildDistributedOnHead(pipeTransportationValues.field(LOSS_COEFFICIENT));
        val distributedOnTail = buildDistributedOnTail();
        val unavailableForDistributionOnHead = buildUnavailableForDistributionOnHead();
        val availableForDistributionOnHead =
                buildAvailableForDistributionOnHead(pipeTransportationValues.field(LOSS_COEFFICIENT));
        val availableForDistributionOnTail = buildAvailableForDistributionOnTail();

        val query = jooq.create()
                .select(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                        coalesce(COUNTERPARTIES.SHORT_NAME, COUNTERPARTIES.NAME).as(COUNTERPARTY_NAME),
                        distributedOnHead.field(HEAD_DISTRIBUTED),
                        distributedOnTail.field(TAIL_DISTRIBUTED),
                        unavailableForDistributionOnHead.field(UNAVAILABLE_HEAD_DISTRIBUTION),
                        pipeTransportationValues.field(LOSS_COEFFICIENT),
                        pipeTransportationValues.field(HEAD_VALUE),
                        pipeTransportationValues.field(TAIL_VALUE),
                        availableForDistributionOnHead.field(AVAILABLE_HEAD_DISTRIBUTION),
                        availableForDistributionOnHead.field(HEAD_DISTRIBUTION_ACT_ID),
                        availableForDistributionOnTail.field(AVAILABLE_TAIL_DISTRIBUTION),
                        availableForDistributionOnTail.field(TAIL_DISTRIBUTION_ACT_ID))
                .from(PLAN_BATCHES)
                .join(SHIPPING_DOCUMENTS)
                    .on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(SHIPPING_DOCUMENTS.ID))
                .leftJoin(COUNTERPARTIES)
                    .on(PLAN_BATCHES.PRODUCER_ID.eq(COUNTERPARTIES.ID))
                .outerApply(pipeTransportationValues)
                .outerApply(distributedOnHead)
                .outerApply(distributedOnTail)
                .outerApply(unavailableForDistributionOnHead)
                .outerApply(availableForDistributionOnHead)
                .outerApply(availableForDistributionOnTail)
                .where(buildCondition(searchCriteria));

        Field<?>[] keys = {
                SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                COUNTERPARTY_NAME,
                distributedOnHead.field(HEAD_DISTRIBUTED),
                distributedOnTail.field(TAIL_DISTRIBUTED),
                unavailableForDistributionOnHead.field(UNAVAILABLE_HEAD_DISTRIBUTION),
                pipeTransportationValues.field(LOSS_COEFFICIENT),
                pipeTransportationValues.field(HEAD_VALUE),
                pipeTransportationValues.field(TAIL_VALUE)
        };

        Field<?>[] values = {
                availableForDistributionOnHead.field(AVAILABLE_HEAD_DISTRIBUTION),
                availableForDistributionOnHead.field(HEAD_DISTRIBUTION_ACT_ID),
                availableForDistributionOnTail.field(AVAILABLE_TAIL_DISTRIBUTION),
                availableForDistributionOnTail.field(TAIL_DISTRIBUTION_ACT_ID)
        };

        return query.fetchGroups(keys, values)
                .entrySet()
                .stream()
                .map(this::convert)
                .collect(Collectors.toList());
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

        List<AvailableDistribution> headDistributionValues = row.getValue()
                .stream()
                .map(r -> buildAvailableDistribution(r, AvailableDistribution.Type.HEAD))
                .filter(Objects::nonNull)
                .distinct()
                .collect(toList());

        List<AvailableDistribution> tailDistributionValues = row.getValue()
                .stream()
                .map(r -> buildAvailableDistribution(r, AvailableDistribution.Type.TAIL))
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        return ActsDistributionInfo.builder()
                .routeTelegramNumber(key.get(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER))
                .headDistributed(key.get(HEAD_DISTRIBUTED))
                .tailDistributed(key.get(TAIL_DISTRIBUTED))
                .unavailableHeadDistribution(key.get(UNAVAILABLE_HEAD_DISTRIBUTION))
                .lossCoefficient(key.get(LOSS_COEFFICIENT))
                .producerName(key.get(COUNTERPARTY_NAME))
                .headMass(key.get(HEAD_VALUE))
                .tailMass(key.get(TAIL_VALUE))
                .availableHeadDistribution(headDistributionValues)
                .availableTailDistribution(tailDistributionValues)
                .build();
    }

    private AvailableDistribution buildAvailableDistribution(Record row, AvailableDistribution.Type type) {
        UUID actId;
        BigDecimal volume;

        switch (type) {
            case HEAD:
                actId = row.get(HEAD_DISTRIBUTION_ACT_ID);
                volume = row.get(AVAILABLE_HEAD_DISTRIBUTION);
                break;
            case TAIL:
                actId = row.get(TAIL_DISTRIBUTION_ACT_ID);
                volume = row.get(AVAILABLE_TAIL_DISTRIBUTION);
                break;
            default:
                throw new IllegalArgumentException("Unexpected distribution type: " + type);
        }

        if (actId == null || volume == null) {
            return null;
        }

        return AvailableDistribution.builder()
                .actId(actId)
                .volume(volume)
                .type(type)
                .build();
    }

    private Select<? extends Record> buildDistributedOnHead(Field<BigDecimal> lossCoefficient) {
        val linkedNextTransshipmentActPositions = getLinkedNextTransshipmentActPositions(TRANSSHIPMENT_ACTS.ID);
        val nextActs = buildNextActsInfo();
        val expectedTailVolume = calculateExpectedTailVolume(lossCoefficient);

        return select(sum(TRANSSHIPMENT_ACTS.VALUE).as(HEAD_DISTRIBUTED))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .outerApply(nextActs)
                .where(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(CargoType.OIL_PRODUCT.name())
                        .and(buildSamePlanBatchCondition())
                        .and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS.eq(ApprovalStatus.APPROVED.name()))
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name()))
                        .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.PIPE))
                        .and(exists(linkedNextTransshipmentActPositions))
                        .and(nextActs.field(VALUE).between(
                                expectedTailVolume.subtract(errorRate),
                                expectedTailVolume.plus(errorRate))));
    }

    private Select<? extends Record> buildDistributedOnTail() {
        return select(sum(TRANSSHIPMENT_ACTS.VALUE).as(TAIL_DISTRIBUTED))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .where(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(CargoType.OIL_PRODUCT.name())
                        .and(buildSamePlanBatchCondition())
                        .and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS.eq(ApprovalStatus.APPROVED.name()))
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name()))
                        .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.PIPE)));
    }

    private Select<? extends Record> buildUnavailableForDistributionOnHead() {
        return select(sum(TRANSSHIPMENT_ACTS.VALUE).as(UNAVAILABLE_HEAD_DISTRIBUTION))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .where(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(CargoType.OIL_PRODUCT.name())
                        .and(buildSamePlanBatchCondition())
                        .and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS.eq(ApprovalStatus.DRAFT.name()))
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name()))
                        .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.PIPE)));
    }

    private Select<? extends Record> buildAvailableForDistributionOnHead(Field<BigDecimal> lossCoefficient) {
        val nextActs = buildNextActsInfo();
        val expectedTailVolume = calculateExpectedTailVolume(lossCoefficient);

        return select(TRANSSHIPMENT_ACTS.VALUE.as(AVAILABLE_HEAD_DISTRIBUTION),
                TRANSSHIPMENT_ACTS.ID.as(HEAD_DISTRIBUTION_ACT_ID))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .outerApply(nextActs)
                .where(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(CargoType.OIL_PRODUCT.name())
                        .and(buildSamePlanBatchCondition())
                        .and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS.eq(ApprovalStatus.APPROVED.name()))
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name()))
                        .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.PIPE))
                        .and(expectedTailVolume.gt(nextActs.field(VALUE).plus(errorRate))));
    }

    private Select<? extends Record> buildAvailableForDistributionOnTail() {
        val positionsWithShipment = buildPositionsWithShipment();

        return select(nullif(TRANSSHIPMENT_ACTS.DOCUMENT_VALUE
                        .subtract(positionsWithShipment.field(SHIPPED_POSITIONS_VALUE)), BigDecimal.ZERO)
                        .as(AVAILABLE_TAIL_DISTRIBUTION),
                TRANSSHIPMENT_ACTS.ID.as(TAIL_DISTRIBUTION_ACT_ID))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .outerApply(positionsWithShipment)
                .where(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(CargoType.OIL_PRODUCT.name())
                        .and(buildSamePlanBatchCondition())
                        .and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS.eq(ApprovalStatus.DRAFT.name()))
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name()))
                        .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.PIPE)));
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
     * Проверка, что во всех позициях в поле Плановая партия указана партия,
     * на которую ссылается заказ с соответствующим номером МП.
     */
    private Condition buildSamePlanBatchCondition() {
        return selectCount()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                        .and(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)))
                .eq(selectCount()
                        .from(TRANSSHIPMENT_ACT_POSITIONS)
                        .where(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                                .and(TRANSSHIPMENT_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID))))
                .andExists(selectOne()
                        .from(TRANSSHIPMENT_ACT_POSITIONS)
                        .where(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                                .and(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))));
    }

    /**
     * Метод считает ожидаемое значение объема на "хвосте".
     * Формула: Объем по акту * (100 - Коэффициент потерь) / 100
     * @param  lossCoefficient Коэффициент потерь
     * @return Ожидаемое значение объема на "хвосте"
     */
    private Field<BigDecimal> calculateExpectedTailVolume(Field<BigDecimal> lossCoefficient) {
        return round(TRANSSHIPMENT_ACTS.VALUE.multiply(
                (cast(BigDecimal.valueOf(100), BigDecimal.class).subtract(lossCoefficient)))
                .divide(100), 3);
    }
}
