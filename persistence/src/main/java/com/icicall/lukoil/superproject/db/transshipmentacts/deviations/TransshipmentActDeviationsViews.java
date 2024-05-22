package com.icicall.lukoil.superproject.db.transshipmentacts.deviations;

import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.db.tables.Shipments;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActPositions;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActs;
import com.icicall.lukoil.superproject.db.views.JooqFields;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.ActionType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.val;
import org.jooq.CommonTableExpression;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationType.PERCENT;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS_AUD;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.tables.CustomRevinfo.CUSTOM_REVINFO;
import static com.icicall.lukoil.superproject.db.tables.TransshipmentActsAud.TRANSSHIPMENT_ACTS_AUD;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getField;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getTable;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DATE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static org.jooq.impl.DSL.abs;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.replace;
import static org.jooq.impl.DSL.rowNumber;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.trunc;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
class TransshipmentActDeviationsViews {
    private static final BigDecimal PERCENT_DEVIATION_BOUND = BigDecimal.valueOf(5);

    private static final TransshipmentActs ACT = TRANSSHIPMENT_ACTS.as("ACT");
    private static final TransshipmentActPositions CURRENT_POSITION =
            TRANSSHIPMENT_ACT_POSITIONS.as("CURRENT_POSITION");
    private static final Shipments CURRENT_SHIPMENT = SHIPMENTS.as("CURRENT_SHIPMENT");
    private static final TransshipmentActPositions INNER_POSITION = TRANSSHIPMENT_ACT_POSITIONS.as("INNER_POSITION");
    private static final Shipments INNER_SHIPMENT = SHIPMENTS.as("INNER_SHIPMENT");

    protected static final Field<UUID> ACT_ID = field("act_id", UUID.class);
    protected static final Field<String> NUMBER = field("number", String.class);
    protected static final Field<String> RESULT_VEHICLE_NUMBERS = field("result_vehicle_numbers", String.class);
    protected static final Field<String> RESULT_POSITION_VOLUMES = field("result_position_volumes", String.class);
    protected static final Field<Integer> ROW_NUM = field("row_num", Integer.class);
    protected static final Field<BigDecimal> POSITION_VOLUME = field("position_volume", BigDecimal.class);
    protected static final Field<BigDecimal> SHIPMENT_WEIGHT = field("shipment_weight", BigDecimal.class);
    protected static final Field<String> SHIPMENT_VEHICLE_NUMBER = field("shipment_vehicle_number", String.class);
    protected static final Field<String> DEVIATION_TYPE = field("deviation_type", String.class);
    protected static final Field<LocalDateTime> LAST_MODIFY_DATE_TIME =
            field("last_modify_date_time", LocalDateTime.class);

    /**
     * CTE, формирующее сгруппированный список отклонений актов.
     * <br>
     * Для одного акта может быть n записей, где одной n записью является
     * множество позиций акта, которые имеют "Зеркальное" отклонение.
     * <br>
     * Основным условием "Зеркального" отклонения является эквивалентность у исходной позиции
     * поля с объемом этой позиции и объемом отгрузки у другой позиции, одновременно с этим, найденная позиция
     * должна быть обратно эквивалентна по этому же условию с исходной позиции.
     * <br>
     * То есть, если у нас есть список позиций:<br>
     *  - Позиция 1 с объемом 10 и объем отгрузки этой позиции 20<br>
     *  - Позиция 2 с объемом 20 и объем отгрузки этой позиции 10<br>
     * <br>
     * То запрос для каждой позиции будет искать соответствующие ей позиции,
     * где объем позиции и объем отгрузки зеркально эквивалентны.
     * <br>
     * Из примера видно, что будет найдена позиция 2, т.к. объем позиции 1 равен объему отгрузки позиции 2,
     * а позиция 2 в свою очередь обратно эквивалентна этому же условию,
     * т.е. объем позиции 2 равен объему отгрузки позиции 1.
     * <br><br>
     * Дополнительная информация касательно колонки {@code ROW_NUM}, она нужна для группировки между
     * позицией для которой ищем "Зеркальные" отклонения
     * ({@code CURRENT_POSITION}) и найденными позициями ({@code INNER_POSITION}).
     */
    protected static CommonTableExpression<? extends Record> getTransshipmentActMirrorDeviations(
            Select<? extends Record> actsWithPossibleDeviation) {
        final String transshipmentActsDeviation = "transshipment_acts_deviation";

        return name(transshipmentActsDeviation)
                .as(select(
                        ACT.ID.as(ACT_ID),
                        ACT.NUMBER.as(NUMBER),
                        ACT.DATE.as(JooqFields.DATE),
                        CURRENT_POSITION.ID,
                        CURRENT_POSITION.VALUE.as(POSITION_VOLUME),
                        CURRENT_SHIPMENT.WEIGHT.as(SHIPMENT_WEIGHT),
                        CURRENT_SHIPMENT.VEHICLE_NUMBER.as(SHIPMENT_VEHICLE_NUMBER),
                        rowNumber().over().orderBy(CURRENT_POSITION.ID).as(ROW_NUM))
                        .from(ACT)
                        .join(CURRENT_POSITION)
                            .on(CURRENT_POSITION.ACT_ID.eq(ACT.ID))
                        .join(CURRENT_SHIPMENT)
                            .on(CURRENT_SHIPMENT.ID.eq(CURRENT_POSITION.SHIPMENT_ID))
                        .join(actsWithPossibleDeviation)
                            .on(actsWithPossibleDeviation.field(ID).eq(ACT.ID))
                        .where(CURRENT_POSITION.DELETED.isFalse()
                                .and(CURRENT_POSITION.INVENTORY_POSITION_ID.isNull())
                                .and(CURRENT_POSITION.VALUE.notEqual(CURRENT_SHIPMENT.WEIGHT))
                                .and(exists(selectOne()
                                        .from(TRANSSHIPMENT_ACT_POSITIONS)
                                        .join(SHIPMENTS)
                                            .on(SHIPMENTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID))
                                        .where(ACT.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID)
                                                .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                                                .and(CURRENT_POSITION.INVENTORY_POSITION_ID.isNull())
                                                .and(CURRENT_POSITION.ID.notEqual(TRANSSHIPMENT_ACT_POSITIONS.ID))
                                                .and(TRANSSHIPMENT_ACT_POSITIONS.VALUE.eq(CURRENT_SHIPMENT.WEIGHT))
                                                .and(CURRENT_POSITION.VALUE.eq(SHIPMENTS.WEIGHT))))))
                        .union(select(
                                getField(transshipmentActsDeviation, ACT_ID),
                                getField(transshipmentActsDeviation, NUMBER),
                                getField(transshipmentActsDeviation, DATE),
                                INNER_POSITION.ID,
                                INNER_POSITION.VALUE,
                                INNER_SHIPMENT.WEIGHT,
                                INNER_SHIPMENT.VEHICLE_NUMBER,
                                getField(transshipmentActsDeviation, ROW_NUM))
                                .from(INNER_POSITION)
                                .join(INNER_SHIPMENT)
                                    .on(INNER_SHIPMENT.ID.eq(INNER_POSITION.SHIPMENT_ID))
                                .join(getTable(transshipmentActsDeviation))
                                    .on(getField(transshipmentActsDeviation, ACT_ID)
                                        .eq(INNER_POSITION.ACT_ID))
                                .where(INNER_POSITION.DELETED.isFalse()
                                        .and(INNER_POSITION.INVENTORY_POSITION_ID.isNull())
                                        .and(INNER_POSITION.VALUE.notEqual(INNER_SHIPMENT.WEIGHT))
                                        .and((INNER_POSITION.VALUE
                                                .eq(getField(transshipmentActsDeviation, SHIPMENT_WEIGHT))
                                                    .and(getField(transshipmentActsDeviation, POSITION_VOLUME)
                                                        .eq(INNER_SHIPMENT.WEIGHT)))))));
    }

    /**
     * Подзапрос, возвращающий акты приема с процентным отклонением при сливе с вагона.
     * <br>
     * Основным алгоритмом поиска таких актов является формула:<br>
     * (Объем отгрузки - Объем позиции) / Объем отгрузки<br>
     * Если результат отклонения более 5%, то включаем акт в результат.
     * @param actsWithPossibleDeviation подзапрос с множеством ID актов приема, которые могут быть с отклонениями
     */
    protected static Select<? extends Record> getTransshipmentActPercentDeviations(
            Select<? extends Record> actsWithPossibleDeviation) {
        Field<BigDecimal> percentDeviation = trunc(abs(SHIPMENTS.WEIGHT.minus(TRANSSHIPMENT_ACT_POSITIONS.VALUE))
                    .div(SHIPMENTS.WEIGHT)
                .multiply(100), 2);

        val percentDeviationQuery = select(
                TRANSSHIPMENT_ACTS.ID.as(ID),
                TRANSSHIPMENT_ACTS.NUMBER.as(NUMBER),
                TRANSSHIPMENT_ACTS.DATE.as(DATE),
                SHIPMENTS.VEHICLE_NUMBER.as(RESULT_VEHICLE_NUMBERS),
                percentDeviation,
                inline(PERCENT.name()).as(DEVIATION_TYPE))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(SHIPMENTS)
                    .on(SHIPMENTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID))
                .join(actsWithPossibleDeviation)
                    .on(actsWithPossibleDeviation.field(ID).eq(TRANSSHIPMENT_ACTS.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                        .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.isNull())
                        .and(TRANSSHIPMENT_ACT_POSITIONS.VALUE.notEqual(SHIPMENTS.WEIGHT)));

        return select(
                percentDeviationQuery.field(ID),
                percentDeviationQuery.field(NUMBER),
                percentDeviationQuery.field(DATE),
                percentDeviationQuery.field(RESULT_VEHICLE_NUMBERS),
                replace(percentDeviationQuery.field(percentDeviation).cast(String.class), ".", ",")
                        .as(RESULT_POSITION_VOLUMES),
                percentDeviationQuery.field(DEVIATION_TYPE))
                .from(percentDeviationQuery)
                .where(percentDeviationQuery.field(percentDeviation).greaterThan(PERCENT_DEVIATION_BOUND));
    }

    protected static Select<? extends Record> getChangedTransshipmentActIds(@NonNull LocalDateTime searchStartDate) {
        val transshipmentActAudSubquery = select(
                extractLocalDateTimeFieldFromEpoch(CUSTOM_REVINFO.TIMESTAMP).as(LAST_MODIFY_DATE_TIME))
                .from(TRANSSHIPMENT_ACTS_AUD)
                .join(CUSTOM_REVINFO)
                    .on(CUSTOM_REVINFO.ID.eq(TRANSSHIPMENT_ACTS_AUD.REV))
                .where(TRANSSHIPMENT_ACTS_AUD.ID.eq(TRANSSHIPMENT_ACTS.ID)
                        .and(TRANSSHIPMENT_ACTS_AUD.REVTYPE.notEqual((byte) 2)));

        val transshipmentActPositionsAudSubquery = select(
                extractLocalDateTimeFieldFromEpoch(CUSTOM_REVINFO.TIMESTAMP).as(LAST_MODIFY_DATE_TIME))
                .from(TRANSSHIPMENT_ACT_POSITIONS_AUD)
                .join(CUSTOM_REVINFO)
                    .on(CUSTOM_REVINFO.ID.eq(TRANSSHIPMENT_ACT_POSITIONS_AUD.REV))
                .where(TRANSSHIPMENT_ACT_POSITIONS_AUD.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                        .and(TRANSSHIPMENT_ACT_POSITIONS_AUD.REVTYPE.notEqual((byte) 2))
                        .and(TRANSSHIPMENT_ACT_POSITIONS_AUD.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)));

        return select(TRANSSHIPMENT_ACTS.ID.as(ID))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACT_TYPES.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(SHIPMENT_CONDITIONS.ID.eq(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID))
                .crossApply(transshipmentActAudSubquery)
                .crossApply(transshipmentActPositionsAudSubquery)
                .where(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(CargoType.OIL_PRODUCT.name())
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name()))
                        .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse())
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.eq(Boolean.FALSE))
                        .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.isNull())
                        .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.RAILWAY)))
                .and(transshipmentActAudSubquery.field(LAST_MODIFY_DATE_TIME).ge(searchStartDate)
                        .or(transshipmentActPositionsAudSubquery.field(LAST_MODIFY_DATE_TIME).ge(searchStartDate)))
                .groupBy(TRANSSHIPMENT_ACTS.ID);
    }

    private static Field<LocalDateTime> extractLocalDateTimeFieldFromEpoch(Field<Long> epochField) {
        return field("to_timestamp({0} / 1000)", LocalDateTime.class, epochField);
    }
}
