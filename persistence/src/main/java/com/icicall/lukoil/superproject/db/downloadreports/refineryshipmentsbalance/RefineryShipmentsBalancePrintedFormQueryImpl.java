package com.icicall.lukoil.superproject.db.downloadreports.refineryshipmentsbalance;

import com.icicall.lukoil.superproject.application.downloadreports.refineryshipmentsbalance.RefineryShipmentsBalancePrintedFormQuery;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.downloadreports.refineryshipmentsbalance.RefineryShipmentsBalancePrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.refineryshipmentsbalance.RefineryShipmentsBalanceSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.tables.ShipmentConditions;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActs;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Record11;
import org.jooq.Record6;
import org.jooq.Result;
import org.jooq.Select;
import org.jooq.SelectHavingStep;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.utils.Constants.HUNDRED;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.LOSS_COEFFICIENT;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.buildPipeTransportationValues;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ROUTE_NODE_ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodeCondition;
import static com.icicall.lukoil.superproject.db.views.RouteNodesViews.getRouteNodesAvailableInTransportHub;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static java.util.stream.Collectors.toList;
import static org.jooq.impl.DSL.cast;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.countDistinct;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.nullif;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RefineryShipmentsBalancePrintedFormQueryImpl implements RefineryShipmentsBalancePrintedFormQuery {

    private static final Field<UUID> REFINERY_ID = field("shipment_refinery_id", UUID.class);
    private static final Field<String> REFINERY_NAME = field("refinery_name", String.class);
    private static final Field<String> TRANSSHIPMENT_POINT = field("transshipment_point", String.class);
    private static final Field<String> PRODUCT_LOCATION = field("product_location", String.class);
    private static final Field<UUID> TRANSSHIPMENT_ACT_ID = field("transshipment_act_id", UUID.class);
    private static final Field<LocalDate> BL_DATE = field("bl_date", LocalDate.class);
    private static final Field<String> BL_NUMBER = field("bl_number", String.class);
    private static final Field<Integer> WAGON_NUMBER = field("wagon_number", Integer.class);
    private static final Field<String> CONTRACT_NUMBER = field("shipment_contract_number", String.class);
    private static final Field<String> PRODUCT_NAME = field("product_name", String.class);
    private static final Field<UUID> PRODUCT_ID = field("product_id", UUID.class);
    private static final Field<UUID> PREVIOUS_ACT_ID = field("previous_act_id", UUID.class);
    private static final Field<UUID> SHIPMENT_ID = field("shipment_id", UUID.class);
    private static final Field<BigDecimal> NOT_PIPE_POSITIONS_VALUE
            = field("not_pipe_positions_value", BigDecimal.class);
    private static final Field<BigDecimal> PIPE_POSITIONS_VALUE
            = field("pipe_positions_value", BigDecimal.class);
    private static final Field<BigDecimal> RECEIPT_ACTS_POSITIONS_VALUE
            = field("receipt_acts_positions_value", BigDecimal.class);
    private static final Field<BigDecimal> RECEIPT_ACTS_POSITIONS_HEAD_VALUE
            = field("receipt_acts_positions_head_value", BigDecimal.class);

    private static final ShipmentConditions SH_SHIPMENT_CONDITIONS = SHIPMENT_CONDITIONS.as("sh_shipment_conditions");
    private static final TransshipmentActs PREVIOUS_ACTS = TRANSSHIPMENT_ACTS.as("previous_acts");

    Jooq jooq;

    @Override
    public RefineryShipmentsBalancePrintedForm perform(@NonNull RefineryShipmentsBalanceSearchCriteria searchCriteria,
                                                       @NonNull ResourceBundle downloadReportBundle) {
        return RefineryShipmentsBalancePrintedForm.builder()
                .sinceDate(getDateFormatter().format(searchCriteria.getSinceDate()))
                .tillDate(getDateFormatter().format(searchCriteria.getTillDate()))
                .balanceDate(getDateFormatter().format(searchCriteria.getBalanceDate()))
                .producers(getProducers(searchCriteria, downloadReportBundle))
                .build();
    }

    private List<RefineryShipmentsBalancePrintedForm.Producer> getProducers(
            @NonNull RefineryShipmentsBalanceSearchCriteria searchCriteria,
            @NonNull ResourceBundle downloadReportBundle) {
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val availableRouteNodes = getRouteNodesAvailableInTransportHub(
                searchCriteria.getTransshipmentPointId(), CargoType.OIL_PRODUCT);
        val reservoirRemainder = downloadReportBundle.getString("reservoirRemainder");
        val wayRemainder = downloadReportBundle.getString("wayRemainder");
        val billOfLadings = getBillOfLadings(searchCriteria, availableMtrClasses);
        val shipmentsOnWay
                = buildShipmentsOnWay(searchCriteria, availableMtrClasses, availableRouteNodes, wayRemainder);
        val reservoirs
                = getReservoirs(searchCriteria, availableMtrClasses, availableRouteNodes, reservoirRemainder);

        val query = jooq.create()
                .withRecursive(availableMtrClasses, availableRouteNodes)
                .select()
                .from(billOfLadings
                        .unionAll(shipmentsOnWay)
                        .unionAll(reservoirs))
                .orderBy(REFINERY_NAME,
                        CONTRACT_NUMBER,
                        PRODUCT_NAME,
                        BL_DATE,
                        BL_NUMBER,
                        PRODUCT_LOCATION.sortAsc(reservoirRemainder, wayRemainder).nullsFirst());

        Field<?>[] keys = {
                REFINERY_ID,
                REFINERY_NAME,
        };

        Field<?>[] values = {
                TRANSSHIPMENT_POINT,
                PRODUCT_LOCATION,
                TRANSSHIPMENT_ACT_ID,
                BL_DATE,
                BL_NUMBER,
                VALUE,
                WAGON_NUMBER,
                CONTRACT_NUMBER,
                PRODUCT_NAME
        };

        return query.fetchGroups(keys, values)
                .entrySet()
                .stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }

    private Select<Record11<UUID, String, String, String, UUID, LocalDate, String,
            BigDecimal, Integer, String, String>> getBillOfLadings(
                    @NonNull RefineryShipmentsBalanceSearchCriteria searchCriteria,
                    @NonNull Table<? extends Record> availableMtrClasses) {
        val tankerName = TankerNamesView.getTankerNameByDate(TRANSSHIPMENT_ACTS.TANKER_ID, TRANSSHIPMENT_ACTS.DATE);

        return select(SHIPMENTS.REFINERY_ID.as(REFINERY_ID),
                COUNTERPARTIES.NAME.as(REFINERY_NAME),
                ROUTE_NODES.NAME.as(TRANSSHIPMENT_POINT),
                tankerName.field(TANKER_NAME_ENGLISH).as(PRODUCT_LOCATION),
                TRANSSHIPMENT_ACTS.ID.as(TRANSSHIPMENT_ACT_ID),
                TRANSSHIPMENT_ACTS.DATE.as(BL_DATE),
                TRANSSHIPMENT_ACTS.NUMBER.as(BL_NUMBER),
                sum(TRANSSHIPMENT_ACT_POSITIONS.VALUE).as(VALUE),
                cast(nullif(countDistinct(SHIPMENTS.WAYBILL_NUMBER,
                                SHIPMENTS.VEHICLE_NUMBER,
                                SHIPMENTS.SHIPMENT_DATE)
                                .filterWhere(SH_SHIPMENT_CONDITIONS.CODE
                                        .eq(KsssCodeConstants.ShipmentCondition.RAILWAY)), 0), Integer.class)
                        .as(WAGON_NUMBER),
                SHIPMENTS.CONTRACT_NUMBER.as(CONTRACT_NUMBER),
                MATERIAL_TECHNICAL_RESOURCES.NAME.as(PRODUCT_NAME))
                .from(SHIPMENTS)
                .join(COUNTERPARTIES)
                    .on(SHIPMENTS.REFINERY_ID.eq(COUNTERPARTIES.ID))
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(SHIPMENTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID))
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID))
                .join(PREVIOUS_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(PREVIOUS_ACTS.ID))
                .join(ROUTE_NODES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(ROUTE_NODES.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(TRANSSHIPMENT_ACTS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .leftJoin(SH_SHIPMENT_CONDITIONS)
                    .on(SHIPMENTS.SHIPMENT_CONDITION_ID.eq(SH_SHIPMENT_CONDITIONS.ID))
                .outerApply(tankerName)
                .where(buildBillOfLadingsCondition(searchCriteria, availableMtrClasses))
                .groupBy(REFINERY_ID,
                        REFINERY_NAME,
                        TRANSSHIPMENT_POINT,
                        PRODUCT_LOCATION,
                        TRANSSHIPMENT_ACT_ID,
                        BL_DATE,
                        BL_NUMBER,
                        CONTRACT_NUMBER,
                        PRODUCT_NAME);
    }

    private Condition buildBillOfLadingsCondition(@NonNull RefineryShipmentsBalanceSearchCriteria searchCriteria,
                                                  @NonNull Table<? extends Record> availableMtrClasses) {
        return availableMtrClasses.field(CARGO_TYPE).eq(CargoType.OIL_PRODUCT.name())
                .and(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(searchCriteria.getTransshipmentPointId()))
                .and(TRANSSHIPMENT_ACTS.DATE.ge(searchCriteria.getSinceDate()))
                .and(TRANSSHIPMENT_ACTS.DATE.lt(searchCriteria.getBalanceDate()))
                .and(SHIPMENTS.SHIPMENT_DATE.between(searchCriteria.getSinceDate(), searchCriteria.getTillDate()))
                .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name()))
                .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse())
                .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.SEA))
                .and(buildRestrictionsCondition(
                        searchCriteria,
                        PREVIOUS_ACTS.TRANSSHIPMENT_POINT_ID,
                        TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID,
                        SHIPMENT_CONDITIONS.ID,
                        SHIPMENTS.REFINERY_ID,
                        MATERIAL_TECHNICAL_RESOURCES.ID))
                .and(buildRefineryCondition(searchCriteria, SHIPMENTS.REFINERY_ID));
    }


    private Select<Record11<UUID, String, String, String, UUID, LocalDate, String,
            BigDecimal, Integer, String, String>>
            buildShipmentsOnWay(@NonNull RefineryShipmentsBalanceSearchCriteria searchCriteria,
                                @NonNull Table<? extends Record> availableMtrClasses,
                                @NonNull Table<? extends Record> availableRouteNodes,
                                @NonNull String wayRemainder) {
        val shipments = buildShipments(searchCriteria, availableMtrClasses, availableRouteNodes);
        val shipmentsOnWayActs = buildShipmentsOnWayActs(searchCriteria, availableMtrClasses, availableRouteNodes);

        return select(REFINERY_ID,
                REFINERY_NAME,
                TRANSSHIPMENT_POINT,
                inline(wayRemainder).as(PRODUCT_LOCATION),
                inline(null, TRANSSHIPMENT_ACT_ID).as(TRANSSHIPMENT_ACT_ID),
                inline(null, BL_DATE).as(BL_DATE),
                inline(null, BL_NUMBER).as(BL_NUMBER),
                sum(VALUE),
                inline(null, WAGON_NUMBER).as(WAGON_NUMBER),
                CONTRACT_NUMBER,
                PRODUCT_NAME)
                .from(shipments
                        .unionAll(shipmentsOnWayActs))
                .groupBy(REFINERY_ID,
                        REFINERY_NAME,
                        CONTRACT_NUMBER,
                        PRODUCT_NAME,
                        TRANSSHIPMENT_POINT);
    }

    /**
     * Подзапрос для первичных отгрузок.
     */
    private SelectHavingStep<Record6<UUID, String, BigDecimal, String, String, String>> buildShipments(
            @NonNull RefineryShipmentsBalanceSearchCriteria searchCriteria,
            @NonNull Table<? extends Record> availableMtrClasses,
            @NonNull Table<? extends Record> availableRouteNodes) {
        val firstShoulderActs = buildFirstShoulderActs(searchCriteria);

        return select(SHIPMENTS.REFINERY_ID.as(REFINERY_ID),
                      COUNTERPARTIES.NAME.as(REFINERY_NAME),
                      sum(SHIPMENTS.WEIGHT).minus(coalesce(sum(firstShoulderActs.field(VALUE)), 0)).as(VALUE),
                      SHIPMENTS.CONTRACT_NUMBER.as(CONTRACT_NUMBER),
                      MATERIAL_TECHNICAL_RESOURCES.NAME.as(PRODUCT_NAME),
                      ROUTE_NODES.NAME.as(TRANSSHIPMENT_POINT))
                .from(SHIPMENTS)
                .join(COUNTERPARTIES)
                    .on(SHIPMENTS.REFINERY_ID.eq(COUNTERPARTIES.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(SHIPMENTS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .leftJoin(firstShoulderActs)
                    .on(SHIPMENTS.ID.eq(firstShoulderActs.field(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID)))
                .join(ROUTE_NODES)
                    .on(ROUTE_NODES.ID.eq(searchCriteria.getTransshipmentPointId()))
                .join(availableRouteNodes)
                    .on(SHIPMENTS.DESTINATION_STATION_ID.eq(availableRouteNodes.field(ROUTE_NODE_ID)))
                .where(buildShipmentsCondition(searchCriteria, availableMtrClasses))
                .groupBy(REFINERY_ID,
                        REFINERY_NAME,
                        CONTRACT_NUMBER,
                        PRODUCT_NAME,
                        TRANSSHIPMENT_POINT);
    }

    private Condition buildShipmentsCondition(@NonNull RefineryShipmentsBalanceSearchCriteria searchCriteria,
                                              @NonNull Table<? extends Record> availableMtrClasses) {
        return SHIPMENTS.SHIPMENT_DATE.between(searchCriteria.getSinceDate(),
                        searchCriteria.getTillDate())
                .and(SHIPMENTS.SHIPMENT_DATE.lt(searchCriteria.getBalanceDate()))
                .and(availableMtrClasses.field(CARGO_TYPE).eq(CargoType.OIL_PRODUCT.name()))
                .and(buildRefineryCondition(searchCriteria, SHIPMENTS.REFINERY_ID))
                .and(buildRestrictionsCondition(
                        searchCriteria,
                        SHIPMENTS.DEPARTURE_STATION_ID,
                        SHIPMENTS.DESTINATION_STATION_ID,
                        SHIPMENTS.SHIPMENT_CONDITION_ID,
                        SHIPMENTS.REFINERY_ID,
                        MATERIAL_TECHNICAL_RESOURCES.ID));
    }

    /**
     * Подзапрос возвращает сумму сгруппированных по отгрузке позиции актов,
     * у которых пустой номер документа предыдущего плеча.
     */
    private Select<? extends Record> buildFirstShoulderActs(
            @NonNull RefineryShipmentsBalanceSearchCriteria searchCriteria) {
        return select(sum(TRANSSHIPMENT_ACT_POSITIONS.VALUE)
                        .as(VALUE),
                TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID)
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .where(TRANSSHIPMENT_ACTS.DATE.ge(searchCriteria.getSinceDate())
                        .and(TRANSSHIPMENT_ACTS.DATE.lt(searchCriteria.getBalanceDate()))
                        .and(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(CargoType.OIL_PRODUCT.name()))
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                        .and(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.isNull()))
                .groupBy(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID);
    }

    /**
     * Подзапрос для отгрузок с узла.
     */
    private SelectHavingStep<Record6<UUID, String, BigDecimal, String, String, String>> buildShipmentsOnWayActs(
            @NonNull RefineryShipmentsBalanceSearchCriteria searchCriteria,
            @NonNull Table<? extends Record> availableMtrClasses,
            @NonNull Table<? extends Record> availableRouteNodes) {

        val dispatchActs = buildDispatchActs(searchCriteria, availableRouteNodes);
        val receiptActs = buildReceiptActs(searchCriteria);

        return select(dispatchActs.field(REFINERY_ID).as(REFINERY_ID),
                      COUNTERPARTIES.NAME.as(REFINERY_NAME),
                      sum(when(dispatchActs.field(PIPE_POSITIONS_VALUE).isNull(),
                              dispatchActs.field(NOT_PIPE_POSITIONS_VALUE)
                                      .sub(coalesce(receiptActs.field(RECEIPT_ACTS_POSITIONS_VALUE), 0)))
                              .otherwise(dispatchActs.field(PIPE_POSITIONS_VALUE)
                                      .sub(coalesce(receiptActs.field(RECEIPT_ACTS_POSITIONS_HEAD_VALUE), 0))))
                              .as(VALUE),
                      dispatchActs.field(CONTRACT_NUMBER).as(CONTRACT_NUMBER),
                      MATERIAL_TECHNICAL_RESOURCES.NAME.as(PRODUCT_NAME),
                      ROUTE_NODES.NAME.as(TRANSSHIPMENT_POINT))
                .from(dispatchActs)
                .join(COUNTERPARTIES)
                    .on(dispatchActs.field(REFINERY_ID).eq(COUNTERPARTIES.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(dispatchActs.field(PRODUCT_ID).eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .leftJoin(receiptActs)
                    .on(dispatchActs.field(TRANSSHIPMENT_ACT_ID).eq(receiptActs.field(PREVIOUS_ACT_ID))
                        .and(dispatchActs.field(SHIPMENT_ID).eq(receiptActs.field(SHIPMENT_ID))))
                .join(ROUTE_NODES)
                    .on(ROUTE_NODES.ID.eq(searchCriteria.getTransshipmentPointId()))
                .where(availableMtrClasses.field(CARGO_TYPE).eq(CargoType.OIL_PRODUCT.name()))
                .groupBy(REFINERY_ID, REFINERY_NAME, CONTRACT_NUMBER, PRODUCT_NAME, TRANSSHIPMENT_POINT);
    }

    /**
     * Позиции отгрузок с узла, сгруппированные по документу, отгрузке и излишку.
     */
    private Select<? extends Record> buildDispatchActs(
            @NonNull RefineryShipmentsBalanceSearchCriteria searchCriteria,
            @NonNull Table<? extends Record> availableRouteNodes) {

        return select(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.as(SHIPMENT_ID),
                      TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.as(TRANSSHIPMENT_ACT_ID),
                      SHIPMENTS.REFINERY_ID.as(REFINERY_ID),
                      SHIPMENTS.CONTRACT_NUMBER.as(CONTRACT_NUMBER),
                      TRANSSHIPMENT_ACTS.MATERIAL_ID.as(PRODUCT_ID),
                      sum(when(SHIPMENT_CONDITIONS.CODE.notEqual(KsssCodeConstants.ShipmentCondition.PIPE),
                              TRANSSHIPMENT_ACT_POSITIONS.VALUE)).as(NOT_PIPE_POSITIONS_VALUE),
                      sum(when(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.PIPE),
                              TRANSSHIPMENT_ACT_POSITIONS.VALUE)).as(PIPE_POSITIONS_VALUE))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .leftJoin(PREVIOUS_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(PREVIOUS_ACTS.ID))
                .join(SHIPMENTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .join(availableRouteNodes)
                    .on(TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID.eq(availableRouteNodes.field(ROUTE_NODE_ID)))
                .where(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                        .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.isNull())
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name()))
                        .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse())
                        .and(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(CargoType.OIL_PRODUCT.name()))
                        .and(TRANSSHIPMENT_ACTS.DATE.ge(searchCriteria.getSinceDate())
                                .and(TRANSSHIPMENT_ACTS.DATE.lt(searchCriteria.getBalanceDate())))
                        .and(SHIPMENTS.SHIPMENT_DATE.between(searchCriteria.getSinceDate(),
                                searchCriteria.getTillDate()))
                        .and(buildRefineryCondition(searchCriteria, SHIPMENTS.REFINERY_ID))
                        .and(buildRestrictionsCondition(
                                searchCriteria,
                                coalesce(PREVIOUS_ACTS.TRANSSHIPMENT_POINT_ID,
                                        SHIPMENTS.DEPARTURE_STATION_ID),
                                TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID,
                                TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID,
                                SHIPMENTS.REFINERY_ID,
                                TRANSSHIPMENT_ACTS.MATERIAL_ID)))
                .groupBy(SHIPMENT_ID,
                         REFINERY_ID,
                         CONTRACT_NUMBER,
                         PRODUCT_ID,
                         TRANSSHIPMENT_ACT_ID);
    }

    /**
     * Позиции актов приема, сгруппированные по номеру документа предыдущего плеча, излишку и отгрузке.
     * RECEIPT_ACTS_POSITIONS_VALUE - сумма сгруппированных позиций.
     * RECEIPT_ACTS_POSITIONS_HEAD_VALUE - сумма расчетного значения на голове сгруппированных позиций.
     */
    private Select<? extends Record> buildReceiptActs(@NonNull RefineryShipmentsBalanceSearchCriteria searchCriteria) {
        val pipeTransportationValues = buildPipeTransportationValues(SHIPPING_DOCUMENTS.ID);

        return select(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.as(PREVIOUS_ACT_ID),
                      TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.as(SHIPMENT_ID),
                      sum(TRANSSHIPMENT_ACT_POSITIONS.VALUE).as(RECEIPT_ACTS_POSITIONS_VALUE),
                      sum((TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(100))
                              .div(cast(HUNDRED, BigDecimal.class)
                                      .sub(pipeTransportationValues.field(LOSS_COEFFICIENT))))
                              .as(RECEIPT_ACTS_POSITIONS_HEAD_VALUE))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .leftJoin(PLAN_BATCHES)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .leftJoin(SHIPPING_DOCUMENTS)
                    .on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(SHIPPING_DOCUMENTS.ID))
                .outerApply(pipeTransportationValues)
                .where(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                        .and(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.isNotNull())
                        .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.isNull())
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name()))
                        .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse())
                        .and(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(CargoType.OIL_PRODUCT.name()))
                        .and(TRANSSHIPMENT_ACTS.DATE.ge(searchCriteria.getSinceDate())
                                .and(TRANSSHIPMENT_ACTS.DATE.lt(searchCriteria.getBalanceDate()))))
                .groupBy(PREVIOUS_ACT_ID, SHIPMENT_ID);
    }

    private SelectHavingStep<Record11<UUID, String, String, String, UUID, LocalDate, String,
            BigDecimal, Integer, String, String>> getReservoirs(
            @NonNull RefineryShipmentsBalanceSearchCriteria searchCriteria,
            @NonNull Table<? extends Record> availableMtrClasses,
            @NonNull Table<? extends Record> availableRouteNodes,
            @NonNull String reservoirRemainder) {

        return select(SHIPMENTS.REFINERY_ID.as(REFINERY_ID),
                      COUNTERPARTIES.NAME.as(REFINERY_NAME),
                      ROUTE_NODES.NAME.as(TRANSSHIPMENT_POINT),
                      inline(reservoirRemainder).as(PRODUCT_LOCATION),
                      inline(null, TRANSSHIPMENT_ACT_ID).as(TRANSSHIPMENT_ACT_ID),
                      inline(null, BL_DATE).as(BL_DATE),
                      inline(null, BL_NUMBER).as(BL_NUMBER),
                      (sum(when(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name()),
                              TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(1))
                              .when(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name()),
                                      coalesce(TRANSSHIPMENT_ACT_POSITIONS.VALUE, BigDecimal.ZERO).multiply(-1))))
                              .as(VALUE),
                      inline(null, WAGON_NUMBER).as(WAGON_NUMBER),
                      SHIPMENTS.CONTRACT_NUMBER.as(CONTRACT_NUMBER),
                      MATERIAL_TECHNICAL_RESOURCES.NAME.as(PRODUCT_NAME))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(SHIPMENTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .join(COUNTERPARTIES)
                    .on(SHIPMENTS.REFINERY_ID.eq(COUNTERPARTIES.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(TRANSSHIPMENT_ACTS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(ROUTE_NODES)
                    .on(ROUTE_NODES.ID.eq(searchCriteria.getTransshipmentPointId()))
                .where(buildReservoirsCondition(searchCriteria, availableMtrClasses, availableRouteNodes))
                .groupBy(REFINERY_ID,
                        REFINERY_NAME,
                        TRANSSHIPMENT_POINT,
                        PRODUCT_LOCATION,
                        CONTRACT_NUMBER,
                        PRODUCT_NAME);
    }

    private Condition buildReservoirsCondition(@NonNull RefineryShipmentsBalanceSearchCriteria searchCriteria,
                                               @NonNull Table<? extends Record> availableMtrClasses,
                                               @NonNull Table<? extends Record> availableRouteNodes) {
        val previousReceiptTypes = TRANSSHIPMENT_ACT_TYPES.as("previous_types");
        val currentReceiptTypes = TRANSSHIPMENT_ACT_TYPES.as("current_types");
        val currentReceiptActs = TRANSSHIPMENT_ACTS.as("current_act");
        val previousReceiptActs = TRANSSHIPMENT_ACTS.as("previous_act");
        val currentReceiptPriorActs = TRANSSHIPMENT_ACTS.as("current_prior_acts");
        val previousReceiptPriorActs = TRANSSHIPMENT_ACTS.as("previous_prior_acts");
        val previousReceiptPositions = TRANSSHIPMENT_ACT_POSITIONS.as("previous_positions");
        val currentReceiptPositions = TRANSSHIPMENT_ACT_POSITIONS.as("current_positions");
        val previousReceiptShipments = SHIPMENTS.as("previous_shipments");
        val currentReceiptShipments = SHIPMENTS.as("current_shipments");
        val previousReceiptProducts = MATERIAL_TECHNICAL_RESOURCES.as("previous_products");
        val currentReceiptProducts = MATERIAL_TECHNICAL_RESOURCES.as("current_products");

        return TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse()
                .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                .and((TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name())
                    .and(exists(selectOne()
                        .from(currentReceiptPositions)
                        .join(currentReceiptActs)
                            .on(currentReceiptPositions.ACT_ID.eq(currentReceiptActs.ID))
                        .join(currentReceiptTypes)
                            .on(currentReceiptTypes.ID.eq(currentReceiptActs.TRANSSHIPMENT_ACT_TYPE_ID))
                        .join(currentReceiptShipments)
                            .on(currentReceiptShipments.ID.eq(currentReceiptPositions.SHIPMENT_ID))
                        .join(currentReceiptProducts)
                            .on(currentReceiptActs.MATERIAL_ID.eq(currentReceiptProducts.ID))
                        .join(availableMtrClasses)
                            .on(currentReceiptProducts.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                        .leftJoin(currentReceiptPriorActs)
                            .on(currentReceiptPositions.PREVIOUS_ACT_ID.eq(currentReceiptPriorActs.ID))
                        .join(availableRouteNodes)
                            .on(currentReceiptActs.TRANSSHIPMENT_POINT_ID.eq(availableRouteNodes.field(ROUTE_NODE_ID)))
                        .where(currentReceiptPositions.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                                .and(currentReceiptPositions.INVENTORY_POSITION_ID.isNull())
                            .and(availableMtrClasses.field(CARGO_TYPE).eq(CargoType.OIL_PRODUCT.name()))
                            .and(currentReceiptShipments.SHIPMENT_DATE.between(
                                    searchCriteria.getSinceDate(), searchCriteria.getTillDate()))
                            .and(currentReceiptActs.DATE.lt(searchCriteria.getBalanceDate())
                                .and(currentReceiptActs.DATE.ge(searchCriteria.getSinceDate())))
                            .and(currentReceiptTypes.ACTION_TYPE.eq(ActionType.RECEIPT.name()))
                            .and(buildRestrictionsCondition(
                                    searchCriteria,
                                    coalesce(currentReceiptPriorActs.TRANSSHIPMENT_POINT_ID,
                                            currentReceiptShipments.DEPARTURE_STATION_ID),
                                    currentReceiptActs.DESTINATION_POINT_ID,
                                    currentReceiptActs.SHIPMENT_CONDITION_ID,
                                    currentReceiptShipments.REFINERY_ID,
                                    currentReceiptActs.MATERIAL_ID))
                            .and(buildRefineryCondition(searchCriteria, currentReceiptShipments.REFINERY_ID))))))
                        .or(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name())
                            .and(exists(selectOne()
                                .from(previousReceiptPositions)
                                .join(previousReceiptActs)
                                    .on(previousReceiptActs.ID.eq(previousReceiptPositions.ACT_ID))
                                .join(previousReceiptTypes)
                                    .on(previousReceiptActs.TRANSSHIPMENT_ACT_TYPE_ID.eq(previousReceiptTypes.ID))
                                .join(previousReceiptShipments)
                                    .on(previousReceiptShipments.ID.eq(previousReceiptPositions.SHIPMENT_ID))
                                .leftJoin(previousReceiptPriorActs)
                                    .on(previousReceiptPositions.PREVIOUS_ACT_ID.eq(previousReceiptPriorActs.ID))
                                .join(previousReceiptProducts)
                                    .on(previousReceiptActs.MATERIAL_ID.eq(previousReceiptProducts.ID))
                                .join(availableMtrClasses)
                                    .on(previousReceiptProducts.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                                .join(availableRouteNodes)
                                    .on(previousReceiptActs.TRANSSHIPMENT_POINT_ID
                                            .eq(availableRouteNodes.field(ROUTE_NODE_ID)))
                                .where(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(previousReceiptPositions.ACT_ID)
                                        .and(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID
                                                .eq(previousReceiptPositions.SHIPMENT_ID))
                                        .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.isNull())
                                        .and(availableMtrClasses.field(CARGO_TYPE).eq(CargoType.OIL_PRODUCT.name()))
                                        .and(TRANSSHIPMENT_ACTS.DATE.lt(searchCriteria.getBalanceDate())
                                                .and(TRANSSHIPMENT_ACTS.DATE.ge(searchCriteria.getSinceDate())))
                                        .and(previousReceiptTypes.ACTION_TYPE.eq(ActionType.RECEIPT.name()))
                                        .and(previousReceiptShipments.SHIPMENT_DATE.between(
                                                searchCriteria.getSinceDate(), searchCriteria.getTillDate()))
                                        .and(previousReceiptActs.DATE.lt(searchCriteria.getBalanceDate())
                                            .and(previousReceiptActs.DATE.ge(searchCriteria.getSinceDate())))
                                        .and(previousReceiptPositions.DELETED.isFalse())
                                        .and(previousReceiptPositions.INVENTORY_POSITION_ID.isNull())
                                        .and(buildRestrictionsCondition(
                                                searchCriteria,
                                                coalesce(previousReceiptPriorActs.TRANSSHIPMENT_POINT_ID,
                                                        previousReceiptShipments.DEPARTURE_STATION_ID),
                                                previousReceiptActs.DESTINATION_POINT_ID,
                                                previousReceiptActs.SHIPMENT_CONDITION_ID,
                                                previousReceiptShipments.REFINERY_ID,
                                                previousReceiptActs.MATERIAL_ID))
                                        .and(buildRefineryCondition(
                                                searchCriteria, previousReceiptShipments.REFINERY_ID)))))));
    }

    private Condition buildRestrictionsCondition(@NonNull RefineryShipmentsBalanceSearchCriteria searchCriteria,
                                                 Field<UUID> departurePointId,
                                                 Field<UUID> destinationPointId,
                                                 Field<UUID> shipmentConditionId,
                                                 Field<UUID> refineryId,
                                                 Field<UUID> mtrId) {

        return permittedRouteNodeCondition(
                searchCriteria.getUsername(),
                departurePointId,
                destinationPointId)
                .and(buildUserRestrictionCondition(searchCriteria.getUsername(),
                        shipmentConditionId,
                        UUID.class,
                        UserRestrictionType.SHIPMENT_CONDITION))
                .and(buildUserRestrictionCondition(searchCriteria.getUsername(),
                        refineryId,
                        UUID.class,
                        UserRestrictionType.PRODUCER))
                .and(buildUserRestrictionCondition(searchCriteria.getUsername(),
                        mtrId,
                        UUID.class,
                        UserRestrictionType.PRODUCT));
    }

    private Condition buildRefineryCondition(@NonNull RefineryShipmentsBalanceSearchCriteria searchCriteria,
                                             Field<UUID> refineryId) {

        if (!CollectionUtils.isEmpty(searchCriteria.getRefineryIds())) {
            return refineryId.in(searchCriteria.getRefineryIds());
        }

        return noCondition();
    }

    private RefineryShipmentsBalancePrintedForm.Producer convert(Map.Entry<Record, Result<Record>> row) {
        Record key = row.getKey();

        var details = row.getValue()
                .stream()
                .map(this::buildDetail)
                .collect(toList());

        return new RefineryShipmentsBalancePrintedForm.Producer(key.get(REFINERY_NAME), details);
    }

    private RefineryShipmentsBalancePrintedForm.ProducerDetail buildDetail(Record row) {
        LocalDate date = row.get(BL_DATE);

        return RefineryShipmentsBalancePrintedForm.ProducerDetail.builder()
                .transshipmentPoint(row.get(TRANSSHIPMENT_POINT))
                .productLocation(row.get(PRODUCT_LOCATION))
                .blDate(date != null
                        ? DateUtils.getDateFormatter().format(date)
                        : null)
                .blNumber(row.get(BL_NUMBER))
                .quantity(row.get(VALUE))
                .numberOfWagons(row.get(WAGON_NUMBER))
                .contract(row.get(CONTRACT_NUMBER))
                .product(row.get(PRODUCT_NAME))
                .build();
    }
}
