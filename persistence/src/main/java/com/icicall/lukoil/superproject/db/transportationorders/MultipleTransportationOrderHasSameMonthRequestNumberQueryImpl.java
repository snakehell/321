package com.icicall.lukoil.superproject.db.transportationorders;

import com.icicall.lukoil.superproject.application.transportationorders.MultipleTransportationOrderHasSameMonthRequestNumberQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrderType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Field;
import org.jooq.Record1;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static com.icicall.lukoil.superproject.db.tables.PlanBatches.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.tables.TransportationOrders.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CREATION_DATE;
import static org.jooq.impl.DSL.asterisk;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.select;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MultipleTransportationOrderHasSameMonthRequestNumberQueryImpl
        implements MultipleTransportationOrderHasSameMonthRequestNumberQuery {
    private static final int FIRST_ORDER_CHANGE_NUMBER = 0;

    Jooq jooq;

    @Override
    public boolean perform(@NonNull Integer outgoingNumber, @NonNull String orderNumber) {
        Field<Boolean> presentOneMonthlyRequestNumber = field(count(asterisk()).eq(1));

        var creationDateFromFirstTransportationOrder = buildFirstCreationDate(orderNumber);

        val monthlyRequestNumbers = select(PLAN_BATCHES.MONTHLY_REQUEST_NUMBER)
                .from(TRANSPORTATION_ORDERS)
                .join(PLAN_BATCHES)
                    .on(PLAN_BATCHES.ID.eq(TRANSPORTATION_ORDERS.PLAN_BATCH_ID))
                .outerApply(creationDateFromFirstTransportationOrder)
                .where(TRANSPORTATION_ORDERS.TRANSPORTATION_ORDER_TYPE.eq(TransportationOrderType.MULTIPLE.name())
                        .and(TRANSPORTATION_ORDERS.OUTGOING_NUMBER.eq(outgoingNumber))
                        .and(TRANSPORTATION_ORDERS.CREATION_DATE
                                .eq(creationDateFromFirstTransportationOrder.field(CREATION_DATE)))
                        .and(TRANSPORTATION_ORDERS.CHANGE_NUMBER.eq(FIRST_ORDER_CHANGE_NUMBER)))
                .groupBy(PLAN_BATCHES.MONTHLY_REQUEST_NUMBER);

        return Boolean.TRUE.equals(jooq.create()
                .select(presentOneMonthlyRequestNumber)
                .from(monthlyRequestNumbers)
                .fetchOne(presentOneMonthlyRequestNumber));
    }

    /**
     * Метод позволяет найти дату создания первого заказа.
     * @param orderNumber Номер транспортного заказа
     * @return Дата первого заказа
     */
    private Select<Record1<LocalDate>> buildFirstCreationDate(@NonNull String orderNumber) {
        return select(TRANSPORTATION_ORDERS.CREATION_DATE.as(CREATION_DATE))
                .from(TRANSPORTATION_ORDERS)
                .where(TRANSPORTATION_ORDERS.NUMBER.eq(orderNumber)
                        .and(TRANSPORTATION_ORDERS.CHANGE_NUMBER.eq(FIRST_ORDER_CHANGE_NUMBER)));
    }
}
