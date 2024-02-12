package com.icicall.lukoil.superproject.db.downloadreports.transportationorderplacements;

import com.icicall.lukoil.superproject.application.downloadreports.transportationorderplacements.TransportationOrderPlacementQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType;
import com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements.OrderPlacementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements.PlanBatchOrderPlacementDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements.PlanBatchOrderPlacementGroupRow;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import com.icicall.lukoil.superproject.db.converters.PlanBatchTypeConverter;
import com.icicall.lukoil.superproject.db.converters.ReadinessStatusConverter;
import com.icicall.lukoil.superproject.db.converters.TransportationOrderTypeConverter;
import com.icicall.lukoil.superproject.db.tables.Counterparties;
import com.icicall.lukoil.superproject.db.tables.RouteNodes;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType.CORRECTION;
import static com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType.CREATION;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesModifiedView.modifiedPlanBatches;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.MAX_CHANGE_NUMBER;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.MAX_SERIAL_NUMBER;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.PLAN_BATCH_ID;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.TRANSPORTATION_ORDER_TYPE;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.buildLastUnloadedTransportationOrderFromRecord;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.getLastUnloadedOrdersTable;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.domain.main.enums.Market.INTERNAL;
import static com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrderType.MULTIPLE;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;

/**
 * Запрос на выборку данных для размещения множественного Транспортного заказа.
 */
@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderPlacementQueryImpl implements TransportationOrderPlacementQuery {
    private static final Counterparties CONSIGNOR = COUNTERPARTIES.as("consignor");
    private static final Counterparties TARIFF_PAYER = COUNTERPARTIES.as("tariff_payer");
    private static final Counterparties PRODUCER = COUNTERPARTIES.as("producer");
    private static final RouteNodes DEPARTURE_POINT = ROUTE_NODES.as("departure_point");
    private static final RouteNodes DESTINATION_POINT = ROUTE_NODES.as("destination_point");
    private static final Counterparties CONSIGNEE = COUNTERPARTIES.as("consignee");

    private static final Field<Boolean> MODIFIED = field("MODIFIED", Boolean.class);

    final Jooq jooq;

    @Override
    public List<PlanBatchOrderPlacementDto> perform(OrderPlacementSearchCriteria searchCriteria) {
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        var lastUnloadedOrdersTable = getLastUnloadedOrdersTable();
        val cargoTypeConverter = new CargoTypeConverter();
        val planBatchTypeConverter = new PlanBatchTypeConverter();
        val transportationOrderTypeConverter = new TransportationOrderTypeConverter();
        val readinessStatusConverter = new ReadinessStatusConverter();
        val modifiedPlanBatchesView = modifiedPlanBatches(PLAN_BATCHES.ID, lastUnloadedOrdersTable.field(ID));

        var query = jooq.create()
                .withRecursive(availableMtrClasses)
                .select(
                        PLAN_BATCHES.ID,
                        PLAN_BATCHES.READINESS_STATUS,
                        BUSINESS_OPERATIONS.CODE,
                        BUSINESS_OPERATIONS.PLAN_BATCH_TYPE,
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
                        PLAN_BATCHES.MONTHLY_REQUEST_NUMBER,
                        availableMtrClasses.field(CARGO_TYPE),
                        lastUnloadedOrdersTable.field(ID),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.SHIPPING_PERIOD),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.QUANTITY),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.NUMBER),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.PAYMENT_ASSIGNMENT_NUMBER),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.PAYMENT_ASSIGNMENT_DATE),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_NUMBER),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_DATE),
                        lastUnloadedOrdersTable.field(MAX_SERIAL_NUMBER),
                        lastUnloadedOrdersTable.field(MAX_CHANGE_NUMBER),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDER_TYPE),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.OUTGOING_NUMBER),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.OUTGOING_NUMBER_DATE),
                        lastUnloadedOrdersTable.field(TRANSPORTATION_ORDERS.MONTHLY_REQUEST_NUMBER),
                        field(exists(modifiedPlanBatchesView)).as(MODIFIED)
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
                .leftJoin(lastUnloadedOrdersTable).on(lastUnloadedOrdersTable.field(PLAN_BATCH_ID).eq(PLAN_BATCHES.ID))
                .leftJoin(OIL_TYPES).on(PLAN_BATCHES.OIL_TYPE_ID.eq(OIL_TYPES.ID))
                .where(buildCondition(searchCriteria, lastUnloadedOrdersTable));

        return query.fetch(row -> convert(
                row,
                availableMtrClasses,
                cargoTypeConverter,
                planBatchTypeConverter,
                transportationOrderTypeConverter,
                readinessStatusConverter,
                lastUnloadedOrdersTable)
        );
    }

    private PlanBatchOrderPlacementDto convert(Record row,
                                               Table<? extends Record> availableMtrClasses,
                                               CargoTypeConverter cargoTypeConverter,
                                               PlanBatchTypeConverter planBatchTypeConverter,
                                               TransportationOrderTypeConverter transportationOrderTypeConverter,
                                               ReadinessStatusConverter readinessStatusConverter,
                                               Table<? extends Record> lastUnloadOrders) {
        CargoType cargoType = row.get(availableMtrClasses.field(CARGO_TYPE), cargoTypeConverter);
        PlanBatchType planBatchType = row.get(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE, planBatchTypeConverter);
        ReadinessStatus readinessStatus = row.get(PLAN_BATCHES.READINESS_STATUS, readinessStatusConverter);

        TransportationOrderDto lastUnloadedOrder = buildLastUnloadedTransportationOrderFromRecord(row, lastUnloadOrders,
                transportationOrderTypeConverter);
        Integer outgoingNumber = extractField(lastUnloadedOrder, TransportationOrderDto::getOutgoingNumber);
        String monthlyRequestNumber = row.get(PLAN_BATCHES.MONTHLY_REQUEST_NUMBER);

        return PlanBatchOrderPlacementDto.builder()
                .id(row.get(PLAN_BATCHES.ID))
                .planBatchType(planBatchType)
                .outgoingNumber(outgoingNumber)
                .readinessStatus(readinessStatus)
                .volume(row.get(PLAN_BATCHES.QUANTITY_NET))
                .cargoName(buildCargoName(row, cargoType))
                .producer(row.get(PRODUCER.NAME))
                .departurePoint(row.get(DEPARTURE_POINT.NAME))
                .destinationPoint(row.get(DESTINATION_POINT.NAME))
                .consignee(row.get(CONSIGNEE.NAME))
                .consignor(row.get(CONSIGNOR.NAME))
                .tariffPayer(row.get(TARIFF_PAYER.NAME))
                .headLossCalculated(row.get(PLAN_BATCHES.HEAD_LOSS_CALCULATED))
                .lastUnloadedOrder(lastUnloadedOrder)
                .groupKey(buildGroupKey(row, outgoingNumber, monthlyRequestNumber))
                .modified(row.get(MODIFIED))
                .monthlyRequestNumber(monthlyRequestNumber)
                .build();
    }

    private String buildCargoName(Record row, CargoType cargoType) {
        if (cargoType == OIL) {
            return row.get(OIL_TYPES.NAME);
        }

        return row.get(MATERIAL_TECHNICAL_RESOURCES.NAME);
    }

    private PlanBatchOrderPlacementGroupRow buildGroupKey(Record row,
                                                          Integer outgoingNumber,
                                                          String monthlyRequestNumber) {
        return new PlanBatchOrderPlacementGroupRow(
                row.get(CONSIGNOR.NAME),
                row.get(TARIFF_PAYER.NAME),
                row.get(PLAN_BATCHES.HEAD_LOSS_CALCULATED),
                outgoingNumber,
                monthlyRequestNumber);
    }

    private Condition buildCondition(OrderPlacementSearchCriteria searchCriteria,
                                     Table<? extends Record> lastUnloadedOrders) {
        Condition condition = PLAN_BATCHES.MARKET.eq(INTERNAL.name());

        condition = condition.and(PLAN_BATCHES.CARGO_TYPE.eq(OIL_PRODUCT.name()));

        Field<UUID> lastUnloadedOrderId = lastUnloadedOrders.field(ID);
        TransportationOrderOperationType currentOperationType = searchCriteria.getOperationType();
        if (CREATION == currentOperationType) {
            condition = condition.and(lastUnloadedOrderId.isNull());
        } else if (CORRECTION == currentOperationType) {
            condition = condition.and(lastUnloadedOrderId.isNotNull())
                    .and(lastUnloadedOrders.field(TRANSPORTATION_ORDER_TYPE).eq(MULTIPLE.name()));
        }

        if (searchCriteria.getShippingPeriod() != null) {
            condition = condition.and(PLAN_BATCHES.SHIPPING_PERIOD.eq(searchCriteria.getShippingPeriod().atDay(1)));
        }

        return condition;
    }
}
