package com.icicall.lukoil.superproject.db.transshipmentacts.deviations;

import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.val;
import org.jooq.CommonTableExpression;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.math.BigDecimal;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHORTAGE_ALLOCATIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.calculateExpectedTailVolume;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getField;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getTable;
import static com.icicall.lukoil.superproject.db.views.JooqFields.COUNT;
import static com.icicall.lukoil.superproject.db.views.JooqFields.POSITION_ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ROW_NUM;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.rowNumber;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;
import static org.jooq.impl.DSL.withRecursive;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TransshipmentActDeviationUtils {

    public static final Field<BigDecimal> POSITION_REMAINS = field("position_remains", BigDecimal.class);
    private static final Field<BigDecimal> TOTAL_REMAINS = field("total_remains", BigDecimal.class);

    /**
     * Получение суммарного отгруженного объема позиции.
     * Считается как сумма всех позиций, ссылающихся на текущий акт
     * как на предыдущее плечо с такой же отгрузкой и излишком,
     * и всех списаний, ссылающихся на позиции текущего акта с такой же отгрузкой и излишком.
     */
    public static Select<? extends Record> buildShippedVolume(Field<UUID> actId,
                                                              Field<UUID> shipmentId,
                                                              Field<UUID> inventoryPositionId) {

        val nextPositions = TRANSSHIPMENT_ACT_POSITIONS.as("next_positions");

        // Подзапрос для получения объемов следующих позиций
        val nextPositionsSubquery = select(nextPositions.VALUE)
                .from(nextPositions)
                .where(nextPositions.PREVIOUS_ACT_ID.eq(actId)
                        .and(nextPositions.SHIPMENT_ID.isNotDistinctFrom(shipmentId))
                        .and(nextPositions.INVENTORY_POSITION_ID.isNotDistinctFrom(inventoryPositionId))
                        .and(nextPositions.DELETED.isFalse()));

        val shortages = SHORTAGE_ALLOCATIONS.as("shortages");
        val transshipmentActPositions = TRANSSHIPMENT_ACT_POSITIONS.as("shortage_transshipment_act_positions");
        val inventoryPositions = INVENTORY_POSITIONS.as("shortage_inventory_positions");

        // Подзапрос для получения объемов списаний
        val shortagesSubquery = select(shortages.VALUE)
                .from(shortages)
                .join(transshipmentActPositions)
                    .on(shortages.TRANSSHIPMENT_ACT_POSITION_ID.eq(transshipmentActPositions.ID))
                .join(inventoryPositions)
                    .on(shortages.INVENTORY_POSITION_ID.eq(inventoryPositions.ID))
                .where(transshipmentActPositions.ACT_ID.eq(actId)
                        .and(transshipmentActPositions.SHIPMENT_ID.isNotDistinctFrom(shipmentId))
                        .and(transshipmentActPositions.INVENTORY_POSITION_ID.isNotDistinctFrom(inventoryPositionId))
                        .and(transshipmentActPositions.DELETED.isFalse())
                        .and(inventoryPositions.DELETED.isFalse()));

        // Объединяем оба запроса на получение объемов и суммируем результаты
        return select(sum(VALUE).as(VALUE))
                .from(nextPositionsSubquery.unionAll(shortagesSubquery));
    }

    /**
     * Получение остатка/отклонения для позиции акта.
     */
    public static Select<? extends Record> buildRemainsInfo(Field<UUID> positionId,
                                                            Field<UUID> actId,
                                                            Field<BigDecimal> totalShipped,
                                                            Field<UUID> shipmentId,
                                                            Field<UUID> inventoryPositionId) {

        return buildRemainsInfo(positionId, actId, totalShipped, shipmentId, inventoryPositionId, null);
    }

    /**
     * Получение остатка/отклонения для позиции акта.
     */
    public static Select<? extends Record> buildRemainsInfo(Field<UUID> positionId,
                                                            Field<UUID> actId,
                                                            Field<BigDecimal> totalShipped,
                                                            Field<UUID> shipmentId,
                                                            Field<UUID> inventoryPositionId,
                                                            BigDecimal lossCoefficient) {

        // Строим CTE для получения ранжированного списка позиций этого же акта с такими же отгрузкой и излишком.
        // Ранжирование происходит на основании даты и номера предыдущего плеча для каждой позиции.
        val positionsQueue = buildActPositionsQueue(actId, shipmentId, inventoryPositionId);
        // На основании отсортированного списка позиций, распределяем в порядке очереди отгруженный объем.
        val fifoCalculation = buildFifoCalculation(positionsQueue,
                coalesce(totalShipped, BigDecimal.ZERO),
                lossCoefficient);

        return withRecursive(positionsQueue, fifoCalculation)
                .select(fifoCalculation.field(POSITION_REMAINS))
                .from(fifoCalculation)
                .where(fifoCalculation.field(POSITION_ID).eq(positionId));
    }

    public static Field<BigDecimal> buildDeviationOrRemainderField(Field<String> actionType,
                                                                   Field<BigDecimal> shipped,
                                                                   Field<BigDecimal> positionRemains) {

        return when(actionType.ne(ActionType.RECEIPT.name()).and(shipped.isNull()), inline((BigDecimal) null))
                .otherwise(positionRemains);
    }

    private static CommonTableExpression<? extends Record> buildActPositionsQueue(Field<UUID> actId,
                                                                                  Field<UUID> shipmentId,
                                                                                  Field<UUID> inventoryPositionId) {
        val prevActs = TRANSSHIPMENT_ACTS.as("prev_acts");
        val currentPositions = TRANSSHIPMENT_ACT_POSITIONS.as("current_positions");

        final String positionsQueue = "positions_queue";
        return name(positionsQueue)
                .as(select(currentPositions.ID.as(POSITION_ID),
                        currentPositions.VALUE.as(VALUE),
                        rowNumber().over().orderBy(prevActs.DATE, prevActs.NUMBER).as(ROW_NUM),
                        count().over().as(COUNT))
                        .from(currentPositions)
                        .leftJoin(prevActs)
                            .on(currentPositions.PREVIOUS_ACT_ID.eq(prevActs.ID))
                        .where(currentPositions.ACT_ID.eq(actId)
                                .and(currentPositions.SHIPMENT_ID.isNotDistinctFrom(shipmentId))
                                .and(currentPositions.INVENTORY_POSITION_ID.isNotDistinctFrom(inventoryPositionId))
                                .and(currentPositions.DELETED.isFalse())));
    }

    private static CommonTableExpression<? extends Record> buildFifoCalculation(
            @NonNull CommonTableExpression<? extends Record> positionsQueue,
            Field<BigDecimal> totalShipped,
            BigDecimal lossCoefficient) {

        Field<BigDecimal> value = lossCoefficient == null
                ? positionsQueue.field(VALUE)
                : calculateExpectedTailVolume(positionsQueue.field(VALUE), lossCoefficient);

        Condition isLastPosition = positionsQueue.field(ROW_NUM).eq(positionsQueue.field(COUNT));

        final String fifoCalculation = "fifo_calculation";
        return name(fifoCalculation)
                .as(select(positionsQueue.field(POSITION_ID).as(POSITION_ID),
                        positionsQueue.field(ROW_NUM).as(ROW_NUM),
                        // В случае если общий отгруженный объем больше, чем объем позиции,
                        // в остаток к распределению записываем Общий отгруженный объем - Объем позиции, иначе 0.
                        when(totalShipped.gt(value),
                                totalShipped.minus(value))
                                .otherwise(BigDecimal.ZERO)
                                .as(TOTAL_REMAINS),
                        // В случае если объем позиции больше, чем общий отгруженный объем,
                        // или позиция является последней к распределению,
                        // в остаток позиции записываем Объем позиции - Общий отгруженный объем, иначе 0.
                        when((value.gt(totalShipped))
                                        .or(isLastPosition),
                                value.minus(totalShipped))
                                .otherwise(BigDecimal.ZERO)
                                .as(POSITION_REMAINS))
                        .from(positionsQueue)
                        .where(positionsQueue.field(ROW_NUM).eq(1))
                        .unionAll(select(positionsQueue.field(POSITION_ID),
                                positionsQueue.field(ROW_NUM),
                                // Аналогичные операции повторяем для остальных позиций в очереди,
                                // при этом используем остаток к распределению, рассчитанный на прошлом шаге.
                                when(getField(fifoCalculation, TOTAL_REMAINS).gt(value),
                                        getField(fifoCalculation, TOTAL_REMAINS).minus(value))
                                        .otherwise(BigDecimal.ZERO)
                                        .as(TOTAL_REMAINS),
                                when((value.gt(getField(fifoCalculation, TOTAL_REMAINS))
                                                .or(isLastPosition)),
                                        value.minus(getField(fifoCalculation, TOTAL_REMAINS)))
                                        .otherwise(BigDecimal.ZERO)
                                        .as(POSITION_REMAINS))
                                .from(getTable(fifoCalculation))
                                .join(positionsQueue)
                                    .on(getField(fifoCalculation, ROW_NUM).plus(1).eq(positionsQueue.field(ROW_NUM)))));
    }
}
