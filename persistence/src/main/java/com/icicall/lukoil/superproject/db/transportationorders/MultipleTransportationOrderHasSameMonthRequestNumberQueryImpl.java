package com.icicall.lukoil.superproject.db.transportationorders;

import com.icicall.lukoil.superproject.application.transportationorders.MultipleTransportationOrderHasSameMonthRequestNumberQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrderType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Field;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;

import static com.icicall.lukoil.superproject.db.tables.PlanBatches.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.tables.TransportationOrders.TRANSPORTATION_ORDERS;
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
    Jooq jooq;

    @Override
    public boolean perform(@NotNull Integer outgoingNumber) {
        final int firstOrderChangeNumber = 0;

        Field<Boolean> presentOneMonthlyRequestNumber = field(count(asterisk()).eq(1));

        val monthlyRequestNumbers = select(PLAN_BATCHES.MONTHLY_REQUEST_NUMBER)
                .from(TRANSPORTATION_ORDERS)
                .join(PLAN_BATCHES)
                    .on(PLAN_BATCHES.ID.eq(TRANSPORTATION_ORDERS.PLAN_BATCH_ID))
                .where(TRANSPORTATION_ORDERS.TRANSPORTATION_ORDER_TYPE.eq(TransportationOrderType.MULTIPLE.name())
                        .and(TRANSPORTATION_ORDERS.OUTGOING_NUMBER.eq(outgoingNumber))
                        .and(TRANSPORTATION_ORDERS.CHANGE_NUMBER.eq(firstOrderChangeNumber)))
                .groupBy(PLAN_BATCHES.MONTHLY_REQUEST_NUMBER);

        return Boolean.TRUE.equals(jooq.create()
                .select(presentOneMonthlyRequestNumber)
                .from(monthlyRequestNumbers)
                .fetchOne(presentOneMonthlyRequestNumber));
    }
}
