package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatches;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static org.jooq.impl.DSL.asterisk;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchesImpl implements PlanBatches {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Collection<PlanBatch> getAll(@NonNull PlanBatchSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(PLAN_BATCHES)
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, PlanBatch.class);
    }

    private Condition buildCondition(PlanBatchSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            condition = condition.and(PLAN_BATCHES.ID.in(searchCriteria.getIds()));
        }

        if (StringUtils.hasText(searchCriteria.getNumber())) {
            condition = condition.and(PLAN_BATCHES.EXTERNAL_CODE.eq(searchCriteria.getNumber()));
        }

        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(PLAN_BATCHES.CARGO_TYPE.eq(searchCriteria.getCargoType().name()));
        }

        if (searchCriteria.getShippingPeriod() != null) {
            condition = condition.and(PLAN_BATCHES.SHIPPING_PERIOD.eq(searchCriteria.getShippingPeriod().atDay(1)));
        }

        return condition;
    }

    @Override
    public PlanBatch get(@NonNull Integer id) {
        return entityManager.find(PlanBatch.class, id);
    }

    @Override
    @Transactional
    public PlanBatch add(PlanBatch planBatch) {
        return entityManager.merge(planBatch);
    }

    @Override
    public Optional<TransportationOrder> findLastLinkedTransportationOrder(@NonNull Integer planBatchId) {
        val query = jooq.create()
                .select(asterisk())
                .from(TRANSPORTATION_ORDERS)
                .where(TRANSPORTATION_ORDERS.PLAN_BATCH_ID.eq(planBatchId))
                .orderBy(TRANSPORTATION_ORDERS.SERIAL_NUMBER.desc(), TRANSPORTATION_ORDERS.CHANGE_NUMBER.desc())
                .limit(1);

        return jooq.fetchOptional(query, TransportationOrder.class);
    }
}
