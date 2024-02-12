package com.icicall.lukoil.superproject.db.transportationorders;

import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.db.converters.TransportationOrderTypeConverter;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.val;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;

import java.time.YearMonth;

import static com.icicall.lukoil.superproject.db.tables.TransportationOrders.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.select;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class LastUnloadedTransportationOrdersView {
    public static final Field<Integer> PLAN_BATCH_ID = field("plan_batch_id", Integer.class);
    public static final Field<Integer> MAX_SERIAL_NUMBER = field("max_serial_number", Integer.class);
    public static final Field<Integer> MAX_CHANGE_NUMBER = field("max_change_number", Integer.class);
    public static final Field<String> TRANSPORTATION_ORDER_TYPE = field("transportation_order_type", String.class);

    public static Table<? extends Record> getLastUnloadedOrdersTable() {
        val lastUnloadedOrders = select(
                TRANSPORTATION_ORDERS.ID.as(ID),
                TRANSPORTATION_ORDERS.PLAN_BATCH_ID.as(PLAN_BATCH_ID),
                TRANSPORTATION_ORDERS.SHIPPING_PERIOD,
                TRANSPORTATION_ORDERS.QUANTITY,
                TRANSPORTATION_ORDERS.NUMBER,
                TRANSPORTATION_ORDERS.CREATION_DATE,
                TRANSPORTATION_ORDERS.ROUTE_ID,
                TRANSPORTATION_ORDERS.EXECUTIVE,
                TRANSPORTATION_ORDERS.PAYMENT_ASSIGNMENT_NUMBER,
                TRANSPORTATION_ORDERS.PAYMENT_ASSIGNMENT_DATE,
                TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_NUMBER,
                TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_DATE,
                TRANSPORTATION_ORDERS.SERIAL_NUMBER,
                max(TRANSPORTATION_ORDERS.SERIAL_NUMBER).over()
                        .partitionBy(TRANSPORTATION_ORDERS.PLAN_BATCH_ID)
                        .as(MAX_SERIAL_NUMBER),
                TRANSPORTATION_ORDERS.CHANGE_NUMBER,
                max(TRANSPORTATION_ORDERS.CHANGE_NUMBER).over()
                        .partitionBy(TRANSPORTATION_ORDERS.PLAN_BATCH_ID)
                        .as(MAX_CHANGE_NUMBER),
                TRANSPORTATION_ORDERS.TRANSPORTATION_ORDER_TYPE.as(TRANSPORTATION_ORDER_TYPE),
                TRANSPORTATION_ORDERS.OUTGOING_NUMBER,
                TRANSPORTATION_ORDERS.OUTGOING_NUMBER_DATE,
                TRANSPORTATION_ORDERS.MONTHLY_REQUEST_NUMBER)
                .from(TRANSPORTATION_ORDERS);

        return select(
                lastUnloadedOrders.field(ID),
                lastUnloadedOrders.field(PLAN_BATCH_ID),
                lastUnloadedOrders.field(TRANSPORTATION_ORDERS.SHIPPING_PERIOD),
                lastUnloadedOrders.field(TRANSPORTATION_ORDERS.QUANTITY),
                lastUnloadedOrders.field(TRANSPORTATION_ORDERS.CREATION_DATE),
                lastUnloadedOrders.field(TRANSPORTATION_ORDERS.ROUTE_ID),
                lastUnloadedOrders.field(TRANSPORTATION_ORDERS.EXECUTIVE),
                lastUnloadedOrders.field(MAX_SERIAL_NUMBER),
                lastUnloadedOrders.field(MAX_CHANGE_NUMBER),
                lastUnloadedOrders.field(TRANSPORTATION_ORDERS.NUMBER),
                lastUnloadedOrders.field(TRANSPORTATION_ORDERS.PAYMENT_ASSIGNMENT_NUMBER),
                lastUnloadedOrders.field(TRANSPORTATION_ORDERS.PAYMENT_ASSIGNMENT_DATE),
                lastUnloadedOrders.field(TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_NUMBER),
                lastUnloadedOrders.field(TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_DATE),
                lastUnloadedOrders.field(TRANSPORTATION_ORDER_TYPE),
                lastUnloadedOrders.field(TRANSPORTATION_ORDERS.OUTGOING_NUMBER),
                lastUnloadedOrders.field(TRANSPORTATION_ORDERS.OUTGOING_NUMBER_DATE),
                lastUnloadedOrders.field(TRANSPORTATION_ORDERS.MONTHLY_REQUEST_NUMBER)
        )
                .from(lastUnloadedOrders)
                .where(lastUnloadedOrders.field(TRANSPORTATION_ORDERS.SERIAL_NUMBER)
                        .eq(lastUnloadedOrders.field(MAX_SERIAL_NUMBER))
                        .and(lastUnloadedOrders.field(TRANSPORTATION_ORDERS.CHANGE_NUMBER)
                                .eq(lastUnloadedOrders.field(MAX_CHANGE_NUMBER))))
                .asTable();
    }

    public static TransportationOrderDto buildLastUnloadedTransportationOrderFromRecord(
            Record row,
            Table<? extends Record> lastUnloadedOrders,
            TransportationOrderTypeConverter transportationOrderTypeConverter) {
        var lastTransportationOrderId = row.get(lastUnloadedOrders.field(ID));

        if (lastTransportationOrderId == null) {
            return null;
        }

        return TransportationOrderDto.builder()
                .id(lastTransportationOrderId)
                .shippingPeriod(YearMonth.from(row.get(lastUnloadedOrders.field(
                        TRANSPORTATION_ORDERS.SHIPPING_PERIOD))))
                .number(row.get(lastUnloadedOrders.field(TRANSPORTATION_ORDERS.NUMBER)))
                .quantity(row.get(lastUnloadedOrders.field(TRANSPORTATION_ORDERS.QUANTITY)))
                .serialNumber(row.get(lastUnloadedOrders.field(MAX_SERIAL_NUMBER)))
                .changeNumber(row.get(lastUnloadedOrders.field(MAX_CHANGE_NUMBER)))
                .paymentAssignmentNumber(row.get(
                        lastUnloadedOrders.field(TRANSPORTATION_ORDERS.PAYMENT_ASSIGNMENT_NUMBER)))
                .paymentAssignmentDate(row.get(lastUnloadedOrders.field(TRANSPORTATION_ORDERS.PAYMENT_ASSIGNMENT_DATE)))
                .routeTelegramNumber(row.get(lastUnloadedOrders.field(TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_NUMBER)))
                .routeTelegramDate(row.get(lastUnloadedOrders.field(TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_DATE)))
                .transportationOrderType(row.get(lastUnloadedOrders.field(TRANSPORTATION_ORDER_TYPE),
                        transportationOrderTypeConverter))
                .outgoingNumber(row.get(lastUnloadedOrders.field(TRANSPORTATION_ORDERS.OUTGOING_NUMBER)))
                .outgoingNumberDate(row.get(lastUnloadedOrders.field(TRANSPORTATION_ORDERS.OUTGOING_NUMBER_DATE)))
                .monthlyRequestNumber(row.get(lastUnloadedOrders.field(TRANSPORTATION_ORDERS.MONTHLY_REQUEST_NUMBER)))
                .build();
    }
}
