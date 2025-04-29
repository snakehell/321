package com.icicall.lukoil.superproject.db.transportationorders;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrders;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrderType.MULTIPLE;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.noCondition;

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
    public Optional<TransportationOrder> findLastLinkedTransportationOrder(@NonNull Integer planBatchId) {
        val query = jooq.create()
                .selectFrom(TRANSPORTATION_ORDERS)
                .where(TRANSPORTATION_ORDERS.PLAN_BATCH_ID.eq(planBatchId))
                .orderBy(TRANSPORTATION_ORDERS.SERIAL_NUMBER.desc(), TRANSPORTATION_ORDERS.CHANGE_NUMBER.desc())
                .limit(1);

        return jooq.fetchOptional(query, TransportationOrder.class);
    }

    /**
     * Метод позволяет найти максимальный номер изменения в рамках множественного заказа.
     * <br>
     * Для каждого транспортного заказа, входящий во множественный заказ, поле {@code outgoingNumber} одинаковое,
     * а договор на транспортировку позволяет избегать коллизий в поле {@code outgoingNumber},
     * т.к. каждый год счетчик этого поля обновляется.
     * @param outgoingNumber Исходящий номер письма
     * @param transportationContractId ID Договора на транспортировку
     * @return Максимальный номер изменения в рамках множественного заказа.
     */
    @Override
    public Optional<Integer> findMaxChangeNumberWithinMultipleOrder(@NonNull Integer outgoingNumber,
                                                                    @NonNull UUID transportationContractId) {
        val maxChangeNumber = max(TRANSPORTATION_ORDERS.CHANGE_NUMBER);

        val query = jooq.create()
                .select(maxChangeNumber)
                .from(TRANSPORTATION_ORDERS)
                .where(TRANSPORTATION_ORDERS.TRANSPORTATION_ORDER_TYPE.eq(MULTIPLE.name())
                        .and(TRANSPORTATION_ORDERS.TRANSPORTATION_CONTRACT_ID.eq(transportationContractId))
                        .and(TRANSPORTATION_ORDERS.OUTGOING_NUMBER.eq(outgoingNumber)));

        return query.fetchOptional(maxChangeNumber, Integer.class);
    }

    private Condition buildCondition(TransportationOrderSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getNumber())) {
            condition = condition.and(TRANSPORTATION_ORDERS.NUMBER.equalIgnoreCase(searchCriteria.getNumber()));
        }

        if (searchCriteria.getPlanBatchId() != null) {
            condition = condition.and(TRANSPORTATION_ORDERS.PLAN_BATCH_ID.eq(searchCriteria.getPlanBatchId()));
        }

        return condition;
    }
}
