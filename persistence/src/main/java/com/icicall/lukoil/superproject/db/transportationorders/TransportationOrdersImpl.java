package com.icicall.lukoil.superproject.db.transportationorders;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrders;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.DatePart;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.time.LocalDate;
import java.time.Year;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.ORDER_SERVICES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SERVICE_PAYMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrderType.MULTIPLE;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.trunc;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrdersImpl implements TransportationOrders {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<TransportationOrder> find(TransportationOrderSearchCriteria searchCriteria) {
        val query = jooq.create()
                .selectFrom(TRANSPORTATION_ORDERS)
                .where(buildCondition(searchCriteria))
                .orderBy(TRANSPORTATION_ORDERS.SERIAL_NUMBER.desc(), TRANSPORTATION_ORDERS.CHANGE_NUMBER.desc())
                .limit(1);

        return jooq.fetchOptional(query, TransportationOrder.class);
    }

    @Override
    public TransportationOrder get(UUID id) {
        return entityManager.find(TransportationOrder.class, id);
    }

    @Override
    public TransportationOrder add(TransportationOrder transportationOrder) {
        return entityManager.merge(transportationOrder);
    }

    @Override
    public Collection<TransportationOrder> getAll(@NonNull TransportationOrderSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(TRANSPORTATION_ORDERS)
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, TransportationOrder.class);
    }

    @Override
    public int getNextSerialNumber(@NonNull UUID transportationContractId) {
        var maxSerialNumberField = max(TRANSPORTATION_ORDERS.SERIAL_NUMBER).as("max_serial_number");

        var query = jooq.create()
                .select(maxSerialNumberField)
                .from(TRANSPORTATION_ORDERS)
                .where(TRANSPORTATION_ORDERS.TRANSPORTATION_CONTRACT_ID.eq(transportationContractId));

        int defaultSerialNumber = 1;

        return query.fetchOptional(r -> r.get(maxSerialNumberField))
                .map(maxSerialNumber -> ++maxSerialNumber)
                .orElse(defaultSerialNumber);
    }

    @Override
    public int getNextOutgoingNumber(CargoType cargoType) {
        val maxOutgoingNumberField = max(TRANSPORTATION_ORDERS.OUTGOING_NUMBER);
        LocalDate currentYear = Year.now().atDay(1);

        var query = jooq.create()
                .select(maxOutgoingNumberField)
                .from(TRANSPORTATION_ORDERS)
                .join(PLAN_BATCHES).on(PLAN_BATCHES.ID.eq(TRANSPORTATION_ORDERS.PLAN_BATCH_ID))
                .where(trunc(TRANSPORTATION_ORDERS.OUTGOING_NUMBER_DATE, DatePart.YEAR).eq(currentYear)
                        .and(PLAN_BATCHES.CARGO_TYPE.eq(cargoType.name())));

        return query.fetchOptional(r -> r.get(maxOutgoingNumberField))
                .map(maxOutgoingNumber -> ++maxOutgoingNumber)
                .orElse(1);
    }

    @Override
    public Optional<TransportationOrder> findLastLinkedTransportationOrder(@NonNull Integer planBatchId) {
        val query = jooq.create()
                .selectFrom(TRANSPORTATION_ORDERS)
                .where(TRANSPORTATION_ORDERS.PLAN_BATCH_ID.eq(planBatchId))
                .orderBy(TRANSPORTATION_ORDERS.SERIAL_NUMBER.desc(), TRANSPORTATION_ORDERS.CHANGE_NUMBER.desc())
                .limit(1);

        return jooq.fetchOptional(query, TransportationOrder.class);
    }

    @Override
    public Optional<Integer> getMaxChangeNumberFromRelatedOrder(@NonNull Integer outgoingNumber,
                                                                @NonNull LocalDate outgoingNumberDate) {
        val query = jooq.create()
                .select(max(TRANSPORTATION_ORDERS.CHANGE_NUMBER)
                        .as("max_change_number"))
                .from(TRANSPORTATION_ORDERS)
                .where(TRANSPORTATION_ORDERS.TRANSPORTATION_ORDER_TYPE.eq(MULTIPLE.name())
                        .and(trunc(TRANSPORTATION_ORDERS.OUTGOING_NUMBER_DATE, DatePart.YEAR)
                                .eq(trunc(outgoingNumberDate, DatePart.YEAR)))
                        .and(TRANSPORTATION_ORDERS.OUTGOING_NUMBER.eq(outgoingNumber)));

        return query.fetchOptional("max_change_number", Integer.class);
    }

    private Condition buildCondition(TransportationOrderSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getCode())) {
            condition = condition.and(TRANSPORTATION_ORDERS.EXTERNAL_CODE.equalIgnoreCase(searchCriteria.getCode()));
        }

        if (StringUtils.hasText(searchCriteria.getNumber())) {
            condition = condition.and(TRANSPORTATION_ORDERS.NUMBER.equalIgnoreCase(searchCriteria.getNumber()));
        }

        if (StringUtils.hasText(searchCriteria.getRouteTelegramNumber())) {
            condition = condition.and(TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_NUMBER
                    .equalIgnoreCase(searchCriteria.getRouteTelegramNumber()));
        }

        if (searchCriteria.getRouteTelegramPeriod() != null) {
            condition = condition.and(TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_DATE
                    .ge(searchCriteria.getRouteTelegramPeriod().atDay(1))
                    .and(TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_DATE.lt(
                            searchCriteria.getRouteTelegramPeriod().plusYears(1).atDay(1))));
        }

        if (searchCriteria.getPlanBatchId() != null) {
            condition = condition.and(TRANSPORTATION_ORDERS.PLAN_BATCH_ID.eq(searchCriteria.getPlanBatchId()));
        }

        if (StringUtils.hasText(searchCriteria.getPaymentAssignmentNumber())) {
            condition = condition.and(TRANSPORTATION_ORDERS.PAYMENT_ASSIGNMENT_NUMBER
                    .equalIgnoreCase(searchCriteria.getPaymentAssignmentNumber()));
        }

        return condition;
    }

    @Override
    public Optional<TransportationOrder> findTransportationOrderBy(@NonNull String servicePaymentId) {
        val query = jooq.create()
                .select(TRANSPORTATION_ORDERS.asterisk())
                .from(TRANSPORTATION_ORDERS)
                .join(ORDER_SERVICES).on(TRANSPORTATION_ORDERS.ID.eq(ORDER_SERVICES.TRANSPORTATION_ORDER_ID))
                .join(SERVICE_PAYMENTS).on(ORDER_SERVICES.ID.eq(SERVICE_PAYMENTS.ORDER_SERVICE_ID))
                .where(SERVICE_PAYMENTS.ID.cast(String.class).eq(servicePaymentId));
        return jooq.fetchOptional(query, TransportationOrder.class);
    }
}
