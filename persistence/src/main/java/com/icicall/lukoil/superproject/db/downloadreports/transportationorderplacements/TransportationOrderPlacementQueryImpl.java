package com.icicall.lukoil.superproject.db.downloadreports.transportationorderplacements;

import com.icicall.lukoil.superproject.application.downloadreports.transportationorderplacements.TransportationOrderPlacementQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.TransportationOrderType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements.PlanBatchOrderPlacementDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.ApprovalStatusConverter;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import com.icicall.lukoil.superproject.db.tables.Counterparties;
import com.icicall.lukoil.superproject.db.tables.RouteNodes;
import com.icicall.lukoil.superproject.db.tables.TransportationOrders;
import com.icicall.lukoil.superproject.domain.main.enums.Market;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Record4;
import org.jooq.Table;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.select;

/**
 * Запрос на выборку данных для размещения Транспортного заказа.
 */
@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderPlacementQueryImpl implements TransportationOrderPlacementQuery {
    final Jooq jooq;

    private static final Field<Integer> MAX_SERIAL_NUMBER = field("max_serial_number", Integer.class);
    private static final Field<Integer> MAX_CHANGE_NUMBER = field("max_change_number", Integer.class);
    private static final Counterparties CONSIGNOR = COUNTERPARTIES.as("consignor");
    private static final Counterparties TARIFF_PAYER = COUNTERPARTIES.as("tariff_payer");
    private static final Counterparties PRODUCER = COUNTERPARTIES.as("producer");
    private static final RouteNodes DEPARTURE_POINT = ROUTE_NODES.as("departure_point");
    private static final RouteNodes DESTINATION_POINT = ROUTE_NODES.as("destination_point");
    private static final Counterparties CONSIGNEE = COUNTERPARTIES.as("consignee");
    private static final TransportationOrders LAST_UNLOADED_ORDERS = TRANSPORTATION_ORDERS.as("last_unloaded_orders");


    @Override
    public List<PlanBatchOrderPlacementDto> perform(PlanBatchSearchCriteria searchCriteria) {
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        var lastUnloadedOrdersTable = getLastUnloadedOrdersTable();
        val cargoTypeConverter = new CargoTypeConverter();
        val approvalStatusConverter = new ApprovalStatusConverter();

        var query = jooq.create()
                .withRecursive(availableMtrClasses)
                .select(
                        PLAN_BATCHES.ID,
                        PLAN_BATCHES.APPROVAL_STATUS,
                        BUSINESS_OPERATIONS.CODE,
                        OIL_TYPES.NAME,
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        PLAN_BATCHES.QUANTITY_NET,
                        PRODUCER.NAME,
                        DEPARTURE_POINT.NAME,
                        DESTINATION_POINT.NAME,
                        CONSIGNEE.NAME,
                        CONSIGNOR.NAME,
                        TARIFF_PAYER.NAME,
                        PLAN_BATCHES.HEAD_LOSS_CALCULATED,
                        availableMtrClasses.field(CARGO_TYPE),
                        lastUnloadedOrdersTable.field(LAST_UNLOADED_ORDERS.ID),
                        lastUnloadedOrdersTable.field(MAX_SERIAL_NUMBER),
                        lastUnloadedOrdersTable.field(LAST_UNLOADED_ORDERS.TRANSPORTATION_ORDER_TYPE)
                )
                .from(PLAN_BATCHES)
                .join(BUSINESS_OPERATIONS).on(PLAN_BATCHES.BUSINESS_OPERATION_ID.eq(BUSINESS_OPERATIONS.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES).on(PLAN_BATCHES.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(availableMtrClasses).on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE
                        .eq(availableMtrClasses.field(CODE)))
                .leftJoin(PRODUCER).on(PRODUCER.ID.eq(PLAN_BATCHES.PRODUCER_ID))
                .leftJoin(DEPARTURE_POINT).on(DEPARTURE_POINT.ID.eq(PLAN_BATCHES.DEPARTURE_POINT_ID))
                .leftJoin(DESTINATION_POINT).on(DESTINATION_POINT.ID.eq(PLAN_BATCHES.DESTINATION_POINT_ID))
                .leftJoin(CONSIGNEE).on(CONSIGNEE.ID.eq(PLAN_BATCHES.CONSIGNEE_ID))
                .join(CONSIGNOR).on(CONSIGNOR.ID.eq(PLAN_BATCHES.CONSIGNOR_ID))
                .leftJoin(TARIFF_PAYER).on(TARIFF_PAYER.ID.eq(PLAN_BATCHES.TRANSPORTATION_TARIFF_PAYER_ID))
                .leftJoin(lastUnloadedOrdersTable).on(lastUnloadedOrdersTable.field(LAST_UNLOADED_ORDERS.PLAN_BATCH_ID)
                        .eq(PLAN_BATCHES.ID))
                .leftJoin(OIL_TYPES).on(PLAN_BATCHES.OIL_TYPE_ID.eq(OIL_TYPES.ID))
                .where(buildCondition(searchCriteria));

        return query.fetch(row -> convert(
                row,
                availableMtrClasses,
                cargoTypeConverter,
                approvalStatusConverter,
                lastUnloadedOrdersTable)
        );
    }

    private Table<Record4<UUID, Integer, Integer, String>> getLastUnloadedOrdersTable() {
        val lastUnloadedOrders = select(
                LAST_UNLOADED_ORDERS.ID,
                LAST_UNLOADED_ORDERS.PLAN_BATCH_ID,
                LAST_UNLOADED_ORDERS.SERIAL_NUMBER,
                max(LAST_UNLOADED_ORDERS.SERIAL_NUMBER).over()
                        .partitionBy(LAST_UNLOADED_ORDERS.PLAN_BATCH_ID)
                        .as(MAX_SERIAL_NUMBER),
                LAST_UNLOADED_ORDERS.CHANGE_NUMBER,
                max(LAST_UNLOADED_ORDERS.CHANGE_NUMBER).over()
                        .partitionBy(LAST_UNLOADED_ORDERS.PLAN_BATCH_ID)
                        .as(MAX_CHANGE_NUMBER),
                LAST_UNLOADED_ORDERS.TRANSPORTATION_ORDER_TYPE)
                .from(LAST_UNLOADED_ORDERS);

        return select(
                lastUnloadedOrders.field(LAST_UNLOADED_ORDERS.ID),
                lastUnloadedOrders.field(LAST_UNLOADED_ORDERS.PLAN_BATCH_ID),
                lastUnloadedOrders.field(MAX_SERIAL_NUMBER),
                lastUnloadedOrders.field(LAST_UNLOADED_ORDERS.TRANSPORTATION_ORDER_TYPE)
        )
                .from(lastUnloadedOrders)
                .where(lastUnloadedOrders.field(LAST_UNLOADED_ORDERS.SERIAL_NUMBER)
                        .eq(lastUnloadedOrders.field(MAX_SERIAL_NUMBER))
                        .and(lastUnloadedOrders.field(LAST_UNLOADED_ORDERS.CHANGE_NUMBER)
                                .eq(lastUnloadedOrders.field(MAX_CHANGE_NUMBER))))
                .asTable("last_uploaded_orders");
    }

    private PlanBatchOrderPlacementDto convert(Record row,
                                               Table<? extends Record> availableMtrClasses,
                                               CargoTypeConverter cargoTypeConverter,
                                               ApprovalStatusConverter approvalStatusConverter,
                                               Table<? extends Record> lastUnloadOrders) {
        CargoType cargoType = row.get(availableMtrClasses.field(CARGO_TYPE), cargoTypeConverter);
        PlanBatchType planBatchType = PlanBatchType.getByBusinessOperationCode(row.get(BUSINESS_OPERATIONS.CODE));

        return PlanBatchOrderPlacementDto.builder()
                .id(row.get(PLAN_BATCHES.ID))
                .planBatchType(planBatchType)
                .approvalStatus(row.get(PLAN_BATCHES.APPROVAL_STATUS, approvalStatusConverter))
                .volume(row.get(PLAN_BATCHES.QUANTITY_NET))
                .cargoName(buildCargoName(row, cargoType))
                .producer(row.get(PRODUCER.NAME))
                .departurePoint(row.get(DEPARTURE_POINT.NAME))
                .destinationPoint(row.get(DESTINATION_POINT.NAME))
                .consignee(row.get(CONSIGNEE.NAME))
                .consignor(row.get(CONSIGNOR.NAME))
                .tariffPayer(row.get(TARIFF_PAYER.NAME))
                .headLossCalculated(row.get(PLAN_BATCHES.HEAD_LOSS_CALCULATED))
                .lastUnloadedOrder(buildLastUnloadedOrder(row, lastUnloadOrders))
                .build();
    }

    private String buildCargoName(Record row, CargoType cargoType) {
        if (cargoType == CargoType.OIL) {
            return row.get(OIL_TYPES.NAME);
        }

        return row.get(MATERIAL_TECHNICAL_RESOURCES.NAME);
    }

    private TransportationOrderDto buildLastUnloadedOrder(Record row,
                                                          Table<? extends Record> lastUnloadOrders) {
        var lastTransportationOrderId = row.get(lastUnloadOrders.field(LAST_UNLOADED_ORDERS.ID));

        if (lastTransportationOrderId == null) {
            return null;
        }

        return TransportationOrderDto.builder()
                .id(row.get(lastUnloadOrders.field(LAST_UNLOADED_ORDERS.ID)))
                .changeNumber(row.get(lastUnloadOrders.field(MAX_SERIAL_NUMBER)))
                .transportationOrderType(
                        TransportationOrderType.valueOf(
                                row.get(lastUnloadOrders.field(LAST_UNLOADED_ORDERS.TRANSPORTATION_ORDER_TYPE))))
                .build();
    }

    private Condition buildCondition(PlanBatchSearchCriteria searchCriteria) {
        Condition condition = DSL.noCondition();

        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(PLAN_BATCHES.CARGO_TYPE.eq(searchCriteria.getCargoType().name()));
        }

        if (searchCriteria.getShippingPeriod() != null) {
            condition = condition.and(PLAN_BATCHES.SHIPPING_PERIOD.eq(searchCriteria.getShippingPeriod().atDay(1)));
        }

        condition = condition.and(PLAN_BATCHES.MARKET.eq(Market.INTERNAL.name()));

        return condition;
    }
}
