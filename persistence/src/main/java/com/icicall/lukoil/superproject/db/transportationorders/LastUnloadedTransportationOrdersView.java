package com.icicall.lukoil.superproject.db.transportationorders;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.val;
import org.jooq.Field;
import org.jooq.Record4;
import org.jooq.Table;

import java.util.UUID;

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


    public static Table<Record4<UUID, Integer, Integer, String>> getLastUnloadedOrdersTable() {
        val lastUnloadedOrders = select(
                TRANSPORTATION_ORDERS.ID.as(ID),
                TRANSPORTATION_ORDERS.PLAN_BATCH_ID.as(PLAN_BATCH_ID),
                TRANSPORTATION_ORDERS.SERIAL_NUMBER,
                max(TRANSPORTATION_ORDERS.SERIAL_NUMBER).over()
                        .partitionBy(TRANSPORTATION_ORDERS.PLAN_BATCH_ID)
                        .as(MAX_SERIAL_NUMBER),
                TRANSPORTATION_ORDERS.CHANGE_NUMBER,
                max(TRANSPORTATION_ORDERS.CHANGE_NUMBER).over()
                        .partitionBy(TRANSPORTATION_ORDERS.PLAN_BATCH_ID)
                        .as(MAX_CHANGE_NUMBER),
                TRANSPORTATION_ORDERS.TRANSPORTATION_ORDER_TYPE.as(TRANSPORTATION_ORDER_TYPE))
                .from(TRANSPORTATION_ORDERS);

        return select(
                lastUnloadedOrders.field(ID),
                lastUnloadedOrders.field(PLAN_BATCH_ID),
                lastUnloadedOrders.field(MAX_SERIAL_NUMBER),
                lastUnloadedOrders.field(TRANSPORTATION_ORDER_TYPE)
        )
                .from(lastUnloadedOrders)
                .where(lastUnloadedOrders.field(TRANSPORTATION_ORDERS.SERIAL_NUMBER)
                        .eq(lastUnloadedOrders.field(MAX_SERIAL_NUMBER))
                        .and(lastUnloadedOrders.field(TRANSPORTATION_ORDERS.CHANGE_NUMBER)
                                .eq(lastUnloadedOrders.field(MAX_CHANGE_NUMBER))))
                .asTable();
    }
}
