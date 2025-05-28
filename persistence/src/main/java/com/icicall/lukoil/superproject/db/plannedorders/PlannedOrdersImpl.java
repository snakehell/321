package com.icicall.lukoil.superproject.db.plannedorders;

import com.icicall.lukoil.superproject.application.plannedorders.PlannedOrders;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrdersSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.plannedorders.PlannedOrder;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.PLANNED_ORDERS;
import static com.icicall.lukoil.superproject.db.plannedorders.PlannedOrdersGeneralInfoView.buildCondition;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlannedOrdersImpl implements PlannedOrders {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<PlannedOrder> find(@NonNull PlannedOrdersSearchCriteria searchCriteria) {
        val query = jooq.create()
                .selectFrom(PLANNED_ORDERS)
                .where(buildCondition(searchCriteria))
                .orderBy(PLANNED_ORDERS.CHANGE_NUMBER.desc())
                .limit(1);
        return jooq.fetchOptional(query, PlannedOrder.class);
    }

    @Override
    public PlannedOrder get(UUID id) {
        return entityManager.find(PlannedOrder.class, id);
    }

    @Override
    @Transactional
    public PlannedOrder add(PlannedOrder plannedOrder) {
        return entityManager.merge(plannedOrder);
    }

    @Override
    public Collection<Integer> getVersions(@NonNull PlannedOrdersSearchCriteria searchCriteria) {
        return jooq.create()
                .select(PLANNED_ORDERS.CHANGE_NUMBER)
                .from(PLANNED_ORDERS)
                .where(buildCondition(searchCriteria))
                .fetch(r -> r.get(PLANNED_ORDERS.CHANGE_NUMBER));
    }
}
