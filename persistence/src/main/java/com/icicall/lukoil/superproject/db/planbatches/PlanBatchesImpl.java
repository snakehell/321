package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatches;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.tables.Contracts;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Record;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.RELATED_PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SALES_PLACES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SUPPLY_DIRECTIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.ProducerSalesPlaceRestrictionConditionBuilder.buildProducerSalesPlaceRestriction;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.selectOne;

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
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val query = jooq.create()
                .withRecursive(availableMtrClasses)
                .select()
                .from(PLAN_BATCHES)
                .join(BUSINESS_OPERATIONS).on(PLAN_BATCHES.BUSINESS_OPERATION_ID.eq(BUSINESS_OPERATIONS.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES).on(PLAN_BATCHES.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .leftJoin(PURCHASE_CONTRACTS).on(PLAN_BATCHES.PURCHASE_CONTRACT_ID.eq(PURCHASE_CONTRACTS.ID))
                .leftJoin(SALES_CONTRACTS).on(PLAN_BATCHES.SALES_CONTRACT_ID.eq(SALES_CONTRACTS.ID))
                .leftJoin(TRANSPORTATION_ORDERS).on(PLAN_BATCHES.TRANSPORTATION_ORDER_ID.eq(TRANSPORTATION_ORDERS.ID))
                .leftJoin(SHIPPING_DOCUMENTS).on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(SHIPPING_DOCUMENTS.ID))
                .leftJoin(COUNTERPARTIES).on(PLAN_BATCHES.PRODUCER_ID.eq(COUNTERPARTIES.ID))
                .leftJoin(SUPPLY_DIRECTIONS).on(PLAN_BATCHES.SUPPLY_DIRECTION_ID.eq(SUPPLY_DIRECTIONS.ID))
                .leftJoin(OIL_TYPES).on(PLAN_BATCHES.OIL_TYPE_ID.eq(OIL_TYPES.ID))
                .leftJoin(SALES_PLACES).on(PLAN_BATCHES.SALES_PLACE_ID.eq(SALES_PLACES.ID))
                .where(buildCondition(searchCriteria, availableMtrClasses));
        return jooq.fetch(query, PlanBatch.class);
    }

    private Condition buildCondition(@NonNull PlanBatchSearchCriteria searchCriteria,
                                     Table<? extends Record> availableMtrClasses) {
        Condition condition = noCondition();

        if (searchCriteria.isRestricted()) {
            val producerSalesPlaceRestriction = buildProducerSalesPlaceRestriction(
                    searchCriteria.getUsername(),
                    PLAN_BATCHES.PRODUCER_ID,
                    PLAN_BATCHES.SALES_PLACE_ID);

            condition = condition.and(producerSalesPlaceRestriction);
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            condition = condition.and(PLAN_BATCHES.ID.in(searchCriteria.getIds()));
        }

        if (StringUtils.hasText(searchCriteria.getTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getTemplate().strip());

            condition = condition.and((PLAN_BATCHES.ID.cast(String.class).like(pattern))
                    .or(PURCHASE_CONTRACTS.REGISTRY_NUMBER.likeIgnoreCase(pattern))
                    .or(PURCHASE_CONTRACTS.FULL_NUMBER.likeIgnoreCase(pattern))
                    .or(PURCHASE_CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER.likeIgnoreCase(pattern))
                    .or(SALES_CONTRACTS.REGISTRY_NUMBER.likeIgnoreCase(pattern))
                    .or(SALES_CONTRACTS.FULL_NUMBER.likeIgnoreCase(pattern))
                    .or(SALES_CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER.likeIgnoreCase(pattern))
                    .or(TRANSPORTATION_ORDERS.NUMBER.likeIgnoreCase(pattern))
                    .or(SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER.likeIgnoreCase(pattern))
                    .or(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER.likeIgnoreCase(pattern)));
        }

        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(availableMtrClasses.field(CARGO_TYPE).eq(searchCriteria.getCargoType().name()));
        }

        if (searchCriteria.getCargoType() == CargoType.OIL_PRODUCT) {
            val mtrRestriction = buildUserRestrictionCondition(
                    searchCriteria.getUsername(),
                    MATERIAL_TECHNICAL_RESOURCES.ID,
                    UUID.class,
                    UserRestrictionType.PRODUCT);

            condition = condition.and(mtrRestriction);
        }

        if (StringUtils.hasText(searchCriteria.getCargoNameTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getCargoNameTemplate());

            condition = condition.and(MATERIAL_TECHNICAL_RESOURCES.NAME.likeIgnoreCase(pattern)
                    .or(MATERIAL_TECHNICAL_RESOURCES.FULL_NAME.likeIgnoreCase(pattern))
                    .or(MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME.likeIgnoreCase(pattern))
                    .or(OIL_TYPES.NAME.likeIgnoreCase(pattern)));
        }

        if (searchCriteria.getMtrNode() != null) {
            condition = condition.and(PLAN_BATCHES.MATERIAL_ID.eq(searchCriteria.getMtrNode().getId()));
        }

        if (searchCriteria.getOilType() != null) {
            condition = condition.and(PLAN_BATCHES.OIL_TYPE_ID.eq(searchCriteria.getOilType().getId()));
        }

        if (searchCriteria.getShippingPeriod() != null) {
            condition = condition.and(PLAN_BATCHES.SHIPPING_PERIOD.eq(searchCriteria.getShippingPeriod().atDay(1)));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getProducerIds())) {
            condition = condition.and(PLAN_BATCHES.PRODUCER_ID.in(searchCriteria.getProducerIds()));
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

        if (!CollectionUtils.isEmpty(searchCriteria.getSalesPlacesIds())) {
            condition = condition.and(PLAN_BATCHES.SALES_PLACE_ID.in(searchCriteria.getSalesPlacesIds()));
        }

        if (StringUtils.hasText(searchCriteria.getSalesPlaceNameTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getSalesPlaceNameTemplate());

            condition = condition.and(SALES_PLACES.NAME.likeIgnoreCase(pattern)
                    .or(SALES_PLACES.FULL_NAME.likeIgnoreCase(pattern))
                    .or(SALES_PLACES.ENGLISH_NAME.likeIgnoreCase(pattern)));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getPlanBatchTypes())) {
            List<String> planBatchTypesName = searchCriteria.getPlanBatchTypes()
                    .stream()
                    .map(Enum::name)
                    .collect(Collectors.toList());

            condition = condition.and(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE.in(planBatchTypesName));
        }

        if (searchCriteria.isParentless()) {
            condition = condition.and(notExists(selectOne()
                    .from(RELATED_PLAN_BATCHES)
                    .where(RELATED_PLAN_BATCHES.PLAN_BATCH_CHILD_ID.eq(PLAN_BATCHES.ID))));
        }

        if (!searchCriteria.isShowDeleted()) {
            condition = condition.and(PLAN_BATCHES.DELETED.eq(false));
        }

        if (searchCriteria.getResourceOwner() != null) {
            condition = condition.and(PLAN_BATCHES.RESOURCE_OWNER_ID.eq(searchCriteria.getResourceOwner().getId()));
        }

        if (searchCriteria.getReadinessStatus() != null) {
            condition = condition.and(PLAN_BATCHES.READINESS_STATUS.eq(searchCriteria.getReadinessStatus().name()));
        }

        if (searchCriteria.isEmptyTransportationOrder()) {
            condition = condition.and(notExists(selectOne()
                    .from(TRANSPORTATION_ORDERS)
                    .where(TRANSPORTATION_ORDERS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))));
        }

        return condition;
    }

    @Override
    public Collection<ExportEntity> getAsExportEntities(@NonNull Collection<Integer> planBatchIds) {
        return jooq.create()
                .select(PLAN_BATCHES.ID,
                        PLAN_BATCHES.INTEGRATION_VERSION)
                .from(PLAN_BATCHES)
                .where(PLAN_BATCHES.ID.in(planBatchIds))
                .fetch(r -> {
                    String id = r.get(PLAN_BATCHES.ID).toString();
                    Instant integrationVersion = Optional.ofNullable(r.get(PLAN_BATCHES.INTEGRATION_VERSION))
                            .map(Timestamp::valueOf)
                            .map(Timestamp::toInstant)
                            .orElse(null);

                    return new ExportEntity() {
                        @Override
                        public String getEntityId() {
                            return id;
                        }

                        @Override
                        public Instant getEntityIntegrationVersion() {
                            return integrationVersion;
                        }
                    };
                });
    }
}
