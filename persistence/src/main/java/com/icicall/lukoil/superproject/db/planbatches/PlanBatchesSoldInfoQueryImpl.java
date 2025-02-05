package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchesSoldInfoQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSoldInfo;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON_GROSS;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.ENLARGED_DIRECTIONS;
import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.PAYMENT_ASSIGNMENT_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SALES_PLACES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.PURCHASE_CONTRACTS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.SALES_CONTRACTS;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.buildCondition;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.getCurrentRequestStatus;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.getDefaultRequestStatus;
import static com.icicall.lukoil.superproject.db.tables.InventoryPositions.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.transportationorders.LastUnloadedTransportationOrdersView.getLastUnloadedOrder;
import static com.icicall.lukoil.superproject.db.transshipmentacts.LinkedNextTransshipmentActPositionsView.buildActInPreviousActNumber;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodeCondition;
import static com.icicall.lukoil.superproject.db.views.ShipmentRestrictionView.buildShipmentRestriction;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchesSoldInfoQueryImpl implements PlanBatchesSoldInfoQuery {
    private static final Field<BigDecimal> SOLD_NET = field("sold_net", BigDecimal.class);
    private static final Field<BigDecimal> SOLD_GROSS = field("sold_gross", BigDecimal.class);
    private static final Field<BigDecimal> SOLD_GOST = field("sold_gost", BigDecimal.class);

    Jooq jooq;

    @Override
    public PlanBatchSoldInfo getSoldInfo(@NonNull PlanBatchSearchCriteria searchCriteria) {
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val positionsPlanBatch = getPositionsPlanBatch(availableMtrClasses, searchCriteria);
        val gostAmount = TRANSSHIPMENT_ACT_POSITION_AMOUNTS.as("gost_amount");
        val grossAmount = TRANSSHIPMENT_ACT_POSITION_AMOUNTS.as("gross_amount");
        val prevAct = TRANSSHIPMENT_ACTS.as("prev_act");

        val acts = buildActs(searchCriteria);

        val convertedNetAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);

        return jooq.create()
                .withRecursive(availableMtrClasses)
                .select(sum(convertedNetAmount).as(SOLD_NET),
                        sum(gostAmount.VALUE).as(SOLD_GOST),
                        sum(grossAmount.VALUE).as(SOLD_GROSS))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(acts)
                    .on(acts.field(TRANSSHIPMENT_ACTS.ID).eq(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID))
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID))
                .join(positionsPlanBatch)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(positionsPlanBatch.field(PLAN_BATCHES.ID)))
                .leftJoin(prevAct)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(prevAct.ID))
                .leftJoin(SHIPMENTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .leftJoin(INVENTORY_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID))
                .leftJoin(INVENTORIES)
                    .on(INVENTORIES.ID.eq(INVENTORY_POSITIONS.INVENTORY_ID))
                .leftJoin(gostAmount)
                    .on(gostAmount.POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                            .and(gostAmount.UOM_ID.eq(select(UOMS.ID)
                                    .from(UOMS)
                                    .where(UOMS.CODE.eq(TON)))))
                .leftJoin(grossAmount)
                    .on(grossAmount.POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                            .and(grossAmount.UOM_ID.eq(select(UOMS.ID)
                                    .from(UOMS)
                                    .where(UOMS.CODE.eq(TON_GROSS)))))
                .where(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                        .and(buildPositionsUserRestrictionCondition(searchCriteria,
                                positionsPlanBatch,
                                prevAct.TRANSSHIPMENT_POINT_ID,
                                acts.field(TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID))))
                .fetchOne(r -> {
                    BigDecimal volumeNet = Optional.ofNullable(r.get(SOLD_NET))
                            .orElse(BigDecimal.ZERO);

                    BigDecimal volumeGross = Optional.ofNullable(r.get(SOLD_GROSS))
                            .orElse(BigDecimal.ZERO);

                    BigDecimal volumeGost = Optional.ofNullable(r.get(SOLD_GOST))
                            .orElse(BigDecimal.ZERO);

                    return new PlanBatchSoldInfo(volumeGross, volumeNet, volumeGost);
                });
    }

    private Condition buildDateCondition(@NonNull PlanBatchSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.getShippingPeriod() != null) {

            condition = condition.and(TRANSSHIPMENT_ACTS.DATE
                    .between(searchCriteria.getShippingPeriod().atDay(1),
                            searchCriteria.getShippingPeriod().atEndOfMonth()));
        } else if (searchCriteria.getShippingMonthSince() != null
                && searchCriteria.getShippingMonthTill() != null) {

            condition = condition.and(TRANSSHIPMENT_ACTS.DATE
                    .between(searchCriteria.getShippingMonthSince().atDay(1),
                            searchCriteria.getShippingMonthTill().atEndOfMonth()));
        }

        return condition;
    }

    private Condition buildPositionsUserRestrictionCondition(PlanBatchSearchCriteria searchCriteria,
                                                             Select<? extends Record> planBatch,
                                                             Field<UUID> prevTransshipmentPoint,
                                                             Field<UUID> actDestinationPoint) {
        String username = searchCriteria.getUsername();

        return buildUserRestrictionCondition(
                username,
                coalesce(SHIPMENTS.REFINERY_ID,
                        planBatch.field(PLAN_BATCHES.PRODUCER_ID),
                        INVENTORY_POSITIONS.REFINERY_ID),
                UUID.class,
                UserRestrictionType.PRODUCER)
                .and(permittedRouteNodeCondition(
                        searchCriteria.getUsername(),
                        coalesce(prevTransshipmentPoint,
                                SHIPMENTS.DEPARTURE_STATION_ID,
                                planBatch.field(PLAN_BATCHES.DEPARTURE_POINT_ID),
                                INVENTORIES.TRANSSHIPMENT_POINT_ID),
                        actDestinationPoint
                ));
    }

    private Select<? extends Record> getPositionsPlanBatch(Table<? extends Record> availableMtrClasses,
                                                           PlanBatchSearchCriteria searchCriteria) {
        val currentRequestStatus = getCurrentRequestStatus();
        val defaultStatusValues = getDefaultRequestStatus();
        val lastUnloadedOrders = getLastUnloadedOrder(PLAN_BATCHES.ID);

        val currentPaymentAssignmentRequestStatus =
                buildCurrentRequestStatus(SHIPPING_DOCUMENTS.ID.cast(String.class),
                        inline(null, INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION),
                        SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES,
                        DataFlow.PAYMENT_ASSIGNMENTS)
                        .asTable("payment_assignment_transfer_status");
        val currentRouteTelegramRequestStatus =
                buildCurrentRequestStatus(SHIPPING_DOCUMENTS.ID.cast(String.class),
                        inline(null, INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION),
                        SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES,
                        DataFlow.ROUTE_TELEGRAMS)
                        .asTable("route_telegram_transfer_status");

        return select(PLAN_BATCHES.ID,
                PLAN_BATCHES.PRODUCER_ID,
                PLAN_BATCHES.DEPARTURE_POINT_ID)
                .from(PLAN_BATCHES)
                .join(BUSINESS_OPERATIONS)
                    .on(PLAN_BATCHES.BUSINESS_OPERATION_ID.eq(BUSINESS_OPERATIONS.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(PLAN_BATCHES.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .leftJoin(PURCHASE_CONTRACTS)
                    .on(PLAN_BATCHES.PURCHASE_CONTRACT_ID.eq(PURCHASE_CONTRACTS.ID))
                .leftJoin(SALES_CONTRACTS)
                    .on(PLAN_BATCHES.SALES_CONTRACT_ID.eq(SALES_CONTRACTS.ID))
                .leftJoin(SHIPPING_DOCUMENTS)
                    .on(SHIPPING_DOCUMENTS.ID.eq(PLAN_BATCHES.SHIPPING_DOCUMENT_ID))
                .leftJoin(SALES_PLACES)
                    .on(PLAN_BATCHES.SALES_PLACE_ID.eq(SALES_PLACES.ID))
                .leftJoin(ENLARGED_DIRECTIONS)
                    .on(SALES_PLACES.ENLARGED_DIRECTION_ID.eq(ENLARGED_DIRECTIONS.ID))
                .join(defaultStatusValues).on(
                        (defaultStatusValues.field(STATUS).eq(TransferStatus.UNAVAILABLE.name())
                                .and(PLAN_BATCHES.READINESS_STATUS.eq(ReadinessStatus.DRAFT.name())))
                                .or(defaultStatusValues.field(STATUS).eq(TransferStatus.ACTUAL_VERSION_NOT_SENT.name())
                                        .and(PLAN_BATCHES.READINESS_STATUS.notEqual(ReadinessStatus.DRAFT.name()))))
                .outerApply(currentRequestStatus)
                .outerApply(lastUnloadedOrders)
                .leftJoin(PAYMENT_ASSIGNMENT_STATUSES)
                    .on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(PAYMENT_ASSIGNMENT_STATUSES.SHIPPING_DOCUMENT_ID))
                .outerApply(currentPaymentAssignmentRequestStatus)
                .outerApply(currentRouteTelegramRequestStatus)
                .where(buildCondition(searchCriteria,
                        availableMtrClasses,
                        lastUnloadedOrders,
                        defaultStatusValues.field(STATUS),
                        currentRequestStatus.field(STATUS),
                        currentPaymentAssignmentRequestStatus.field(STATUS),
                        currentRouteTelegramRequestStatus.field(STATUS)));
    }

    private Select<? extends Record> buildActs(@NonNull PlanBatchSearchCriteria searchCriteria) {
        val shipmentConditionsRestriction = buildShipmentRestriction(searchCriteria.getUsername());

        return select(TRANSSHIPMENT_ACTS.ID,
                TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID)
                .from(TRANSSHIPMENT_ACTS)
                .join(shipmentConditionsRestriction)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID
                            .eq(shipmentConditionsRestriction.field(SHIPMENT_CONDITIONS.ID)))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACT_TYPES.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID))
                .where(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(CargoType.OIL.name())
                        .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse())
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.ne(ActionType.COMMISSION_ACCEPTANCE.name()))
                        .and(buildDateCondition(searchCriteria))
                        .and(notExists(buildActInPreviousActNumber(TRANSSHIPMENT_ACTS.ID))));
    }
}
