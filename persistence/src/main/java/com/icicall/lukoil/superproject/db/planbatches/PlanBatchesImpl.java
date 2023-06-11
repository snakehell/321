package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatches;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.tables.Contracts;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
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

import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SUPPLY_DIRECTIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static org.jooq.impl.DSL.asterisk;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchesImpl implements PlanBatches {
    private static final Contracts PURCHASE_CONTRACTS = CONTRACTS.as("PURCHASE_CONTRACTS");
    private static final Contracts SALES_CONTRACTS = CONTRACTS.as("SALES_CONTRACTS");

    Jooq jooq;
    EntityManager entityManager;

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
    public Collection<PlanBatch> getAll(@NonNull PlanBatchSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(PLAN_BATCHES)
                .join(MATERIAL_TECHNICAL_RESOURCES).on(PLAN_BATCHES.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .leftJoin(PURCHASE_CONTRACTS).on(PLAN_BATCHES.PURCHASE_CONTRACT_ID.eq(PURCHASE_CONTRACTS.ID))
                .leftJoin(SALES_CONTRACTS).on(PLAN_BATCHES.SALES_CONTRACT_ID.eq(SALES_CONTRACTS.ID))
                .leftJoin(TRANSPORTATION_ORDERS).on(PLAN_BATCHES.TRANSPORTATION_ORDER_ID.eq(TRANSPORTATION_ORDERS.ID))
                .leftJoin(COUNTERPARTIES).on(PLAN_BATCHES.PRODUCER_ID.eq(COUNTERPARTIES.ID))
                .leftJoin(SUPPLY_DIRECTIONS).on(PLAN_BATCHES.SUPPLY_DIRECTION_ID.eq(SUPPLY_DIRECTIONS.ID))
                .leftJoin(OIL_TYPES).on(PLAN_BATCHES.OIL_TYPE_ID.eq(OIL_TYPES.ID))
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, PlanBatch.class);
    }

    private Condition buildCondition(@NonNull PlanBatchSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            condition = condition.and(PLAN_BATCHES.ID.in(searchCriteria.getIds()));
        }

        if (StringUtils.hasText(searchCriteria.getTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getTemplate().strip());

            condition = condition.and((PLAN_BATCHES.ID.cast(String.class).like(pattern))
                    .or(PURCHASE_CONTRACTS.REGISTRY_NUMBER.likeIgnoreCase(pattern))
                    .or(PURCHASE_CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER.likeIgnoreCase(pattern))
                    .or(SALES_CONTRACTS.REGISTRY_NUMBER.likeIgnoreCase(pattern))
                    .or(SALES_CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER.likeIgnoreCase(pattern))
                    .or(TRANSPORTATION_ORDERS.NUMBER.likeIgnoreCase(pattern))
                    .or(TRANSPORTATION_ORDERS.PAYMENT_ASSIGNMENT_NUMBER.likeIgnoreCase(pattern))
                    .or(TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_NUMBER.likeIgnoreCase(pattern)));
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

        if (searchCriteria.getProducer() != null) {
            condition = condition.and(PLAN_BATCHES.PRODUCER_ID.eq(searchCriteria.getProducer().getId()));
        }

        if (StringUtils.hasText(searchCriteria.getProducerNameTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getProducerNameTemplate());

            condition = condition.and(COUNTERPARTIES.NAME.likeIgnoreCase(pattern)
                    .or(COUNTERPARTIES.FULL_NAME.likeIgnoreCase(pattern))
                    .or(COUNTERPARTIES.SHORT_NAME.likeIgnoreCase(pattern))
                    .or(COUNTERPARTIES.ENGLISH_NAME.likeIgnoreCase(pattern)));
        }

        if (searchCriteria.getSupplyDirection() != null) {
            condition = condition.and(PLAN_BATCHES.SUPPLY_DIRECTION_ID.eq(searchCriteria.getSupplyDirection().getId()));
        }

        if (StringUtils.hasText(searchCriteria.getSupplyDirectionNameTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getSupplyDirectionNameTemplate());

            condition = condition.and(SUPPLY_DIRECTIONS.NAME.likeIgnoreCase(pattern)
                    .or(SUPPLY_DIRECTIONS.ENGLISH_NAME.likeIgnoreCase(pattern)));
        }

        return condition;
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
