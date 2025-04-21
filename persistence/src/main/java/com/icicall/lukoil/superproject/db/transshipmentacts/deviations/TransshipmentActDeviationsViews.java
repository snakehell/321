package com.icicall.lukoil.superproject.db.transshipmentacts.deviations;

import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.db.tables.Shipments;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActPositions;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActs;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.ActionType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.val;
import org.jooq.CommonTableExpression;
import org.jooq.Field;
import org.jooq.JSONB;
import org.jooq.Record;
import org.jooq.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationDeviationData.Fields;
import static com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationType.MIRROR;
import static com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationType.PERCENT;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS_AUD;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.tables.CustomRevinfo.CUSTOM_REVINFO;
import static com.icicall.lukoil.superproject.db.tables.RouteNodes.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.tables.TransshipmentActsAud.TRANSSHIPMENT_ACTS_AUD;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getField;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getTable;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DATE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DOCUMENT_NUMBER;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static org.jooq.impl.DSL.abs;
import static org.jooq.impl.DSL.arrayAggDistinct;
import static org.jooq.impl.DSL.asterisk;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.jsonbObject;
import static org.jooq.impl.DSL.key;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.rowNumber;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.trunc;
import static org.jooq.impl.DSL.withRecursive;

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
    protected static final Field<String> TRANSSHIPMENT_POINT_NAME = field("transshipment_point_name", String.class);
    protected static final Field<JSONB[]> RESULT_DEVIATION_DATA = field("result_deviation_data", JSONB[].class);
    protected static final Field<Integer> ROW_NUM = field("row_num", Integer.class);
    protected static final Field<BigDecimal> POSITION_VOLUME = field("position_volume", BigDecimal.class);
    protected static final Field<BigDecimal> SHIPMENT_WEIGHT = field("shipment_weight", BigDecimal.class);
    protected static final Field<String> SHIPMENT_VEHICLE_NUMBER = field("shipment_vehicle_number", String.class);
    protected static final Field<String> SHIPMENT_WAYBILL_NUMBER = field("shipment_waybill_number", String.class);
    protected static final Field<String> SHIPMENT_CONTRACT_NUMBER = field("shipment_contract_number", String.class);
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
                        ACT.NUMBER.as(DOCUMENT_NUMBER),
                        ACT.DATE.as(DATE),
                        ROUTE_NODES.NAME.as(TRANSSHIPMENT_POINT_NAME),
                        CURRENT_POSITION.ID,
                        CURRENT_POSITION.VALUE.as(POSITION_VOLUME),
                        CURRENT_SHIPMENT.WEIGHT.as(SHIPMENT_WEIGHT),
                        CURRENT_SHIPMENT.VEHICLE_NUMBER.as(SHIPMENT_VEHICLE_NUMBER),
                        CURRENT_SHIPMENT.WAYBILL_NUMBER.as(SHIPMENT_WAYBILL_NUMBER),
                        CURRENT_SHIPMENT.CONTRACT_NUMBER.as(SHIPMENT_CONTRACT_NUMBER),
                        rowNumber().over().orderBy(CURRENT_POSITION.ID).as(ROW_NUM))
                        .from(ACT)
                        .join(ROUTE_NODES)
                            .on(ROUTE_NODES.ID.eq(ACT.TRANSSHIPMENT_POINT_ID))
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
                                getField(transshipmentActsDeviation, DOCUMENT_NUMBER),
                                getField(transshipmentActsDeviation, DATE),
                                getField(transshipmentActsDeviation, TRANSSHIPMENT_POINT_NAME),
                                INNER_POSITION.ID,
                                INNER_POSITION.VALUE,
                                INNER_SHIPMENT.WEIGHT,
                                INNER_SHIPMENT.VEHICLE_NUMBER,
                                INNER_SHIPMENT.WAYBILL_NUMBER,
                                INNER_SHIPMENT.CONTRACT_NUMBER,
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

    protected static Select<? extends Record> getSelectFromRecursiveQuery(
            CommonTableExpression<? extends Record> deviations) {
        val groupedDeviationResults = select(
                deviations.field(ACT_ID),
                deviations.field(DOCUMENT_NUMBER),
                deviations.field(DATE),
                deviations.field(TRANSSHIPMENT_POINT_NAME),
                arrayAggDistinct(
                        jsonbObject(
                                key(Fields.wagonNumber).value(deviations.field(SHIPMENT_VEHICLE_NUMBER)),
                                key(Fields.waybillNumber).value(deviations.field(SHIPMENT_WAYBILL_NUMBER)),
                                key(Fields.contractNumber).value(deviations.field(SHIPMENT_CONTRACT_NUMBER)),
                                key(Fields.deviationVolume).value(deviations.field(POSITION_VOLUME)),
                                key(Fields.deviationType).value(MIRROR.name()))
                ).as(RESULT_DEVIATION_DATA),
                inline(MIRROR.name()).as(DEVIATION_TYPE))
                .from(deviations)
                .groupBy(deviations.field(ACT_ID),
                        deviations.field(DOCUMENT_NUMBER),
                        deviations.field(DATE),
                        deviations.field(TRANSSHIPMENT_POINT_NAME),
                        deviations.field(ROW_NUM));

        return withRecursive(deviations)
                .select(asterisk())
                .from(groupedDeviationResults)
                .groupBy(groupedDeviationResults.field(ACT_ID),
                        groupedDeviationResults.field(DOCUMENT_NUMBER),
                        groupedDeviationResults.field(DATE),
                        groupedDeviationResults.field(TRANSSHIPMENT_POINT_NAME),
                        groupedDeviationResults.field(RESULT_DEVIATION_DATA),
                        groupedDeviationResults.field(DEVIATION_TYPE));
    }

    /**
     * Подзапрос, возвращающий акты приема с процентным отклонением при сливе с вагона.
     * <br>
     * Основным алгоритмом поиска таких актов является формула:<br>
     * (|Объем отгрузки - Объем позиции|) / Объем отгрузки<br>
     * Если результат отклонения более 5%, то включаем акт в результат.
     * @param actsWithPossibleDeviation подзапрос с множеством ID актов приема, которые могут быть с отклонениями
     */
    protected static Select<? extends Record> getTransshipmentActPercentDeviations(
            Select<? extends Record> actsWithPossibleDeviation) {
        Field<BigDecimal> percentDeviation = trunc(abs(SHIPMENTS.WEIGHT.minus(TRANSSHIPMENT_ACT_POSITIONS.VALUE))
                    .div(SHIPMENTS.WEIGHT)
                .multiply(100), 2);

        return select(
                TRANSSHIPMENT_ACTS.ID.as(ID),
                TRANSSHIPMENT_ACTS.NUMBER.as(DOCUMENT_NUMBER),
                TRANSSHIPMENT_ACTS.DATE.as(DATE),
                ROUTE_NODES.NAME.as(TRANSSHIPMENT_POINT_NAME),
                arrayAggDistinct(
                        jsonbObject(
                                key(Fields.wagonNumber).value(SHIPMENTS.VEHICLE_NUMBER),
                                key(Fields.waybillNumber).value(SHIPMENTS.WAYBILL_NUMBER),
                                key(Fields.contractNumber).value(SHIPMENTS.CONTRACT_NUMBER),
                                key(Fields.deviationVolume).value(percentDeviation),
                                key(Fields.deviationType).value(PERCENT.name()))
                ).as(RESULT_DEVIATION_DATA),
                inline(PERCENT.name()).as(DEVIATION_TYPE))
                .from(TRANSSHIPMENT_ACTS)
                .join(ROUTE_NODES)
                    .on(ROUTE_NODES.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID))
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(SHIPMENTS)
                    .on(SHIPMENTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID))
                .join(actsWithPossibleDeviation)
                    .on(actsWithPossibleDeviation.field(ID).eq(TRANSSHIPMENT_ACTS.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                        .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.isNull())
                        .and(TRANSSHIPMENT_ACT_POSITIONS.VALUE.notEqual(SHIPMENTS.WEIGHT))
                        .and(percentDeviation.greaterThan(PERCENT_DEVIATION_BOUND)))
                .groupBy(TRANSSHIPMENT_ACTS.ID,
                        TRANSSHIPMENT_ACTS.NUMBER,
                        TRANSSHIPMENT_ACTS.DATE,
                        ROUTE_NODES.NAME,
                        SHIPMENTS.WEIGHT,
                        TRANSSHIPMENT_ACT_POSITIONS.VALUE);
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
