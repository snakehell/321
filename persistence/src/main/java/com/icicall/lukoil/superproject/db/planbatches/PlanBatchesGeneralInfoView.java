package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.CompareStatus;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.enums.ShippingPeriodType;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.db.routines.GetCounterpartyData;
import com.icicall.lukoil.superproject.db.tables.Contracts;
import com.icicall.lukoil.superproject.db.tables.CustomCargoDeclarations;
import com.icicall.lukoil.superproject.db.tables.PlanBatches;
import com.icicall.lukoil.superproject.db.tables.RouteNodes;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.NonNull;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.Table;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.BARREL;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON_GROSS;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Routines.getCounterpartyData;
import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_CARGO_DECLARATIONS;
import static com.icicall.lukoil.superproject.db.Tables.ENLARGED_DIRECTIONS;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PAYMENT_ASSIGNMENT_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCH_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCH_SUBSOIL_TRACT_VOLUMES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static com.icicall.lukoil.superproject.db.views.JooqFields.BARREL_VOLUME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GOST;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.ProducerSalesPlaceRestrictionConditionBuilder.buildProducerSalesPlaceRestriction;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.row;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectDistinct;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.values;
import static org.jooq.impl.DSL.when;

public class PlanBatchesGeneralInfoView {
    protected static final Contracts PURCHASE_CONTRACTS = CONTRACTS.as("purchase_contracts");
    protected static final Contracts SALES_CONTRACTS = CONTRACTS.as("sales_contracts");
    protected static final Contracts TRANSPORTATION_CONTRACTS = CONTRACTS.as("transportation_contracts");
    protected static final RouteNodes DEPARTURE_POINT = ROUTE_NODES.as("departure_point");
    protected static final RouteNodes DESTINATION_POINT = ROUTE_NODES.as("destination_point");
    protected static final GetCounterpartyData CONSIGNEE =
            getCounterpartyData(PLAN_BATCHES.CONSIGNEE_ID, PLAN_BATCHES.CREATION_DATE).as("consignee");
    protected static final GetCounterpartyData SUB_CONSIGNEE =
            getCounterpartyData(PLAN_BATCHES.SUB_CONSIGNEE_ID, PLAN_BATCHES.CREATION_DATE).as("sub_consignee");
    protected static final GetCounterpartyData RESOURCE_OWNER =
            getCounterpartyData(PLAN_BATCHES.RESOURCE_OWNER_ID, PLAN_BATCHES.CREATION_DATE).as("resource_owner");
    protected static final GetCounterpartyData PRODUCER =
            getCounterpartyData(PLAN_BATCHES.PRODUCER_ID, PLAN_BATCHES.CREATION_DATE).as("producer");
    protected static final GetCounterpartyData CUSTOMER =
            getCounterpartyData(PLAN_BATCHES.CUSTOMER_ID, PLAN_BATCHES.CREATION_DATE).as("customer");
    protected static final CustomCargoDeclarations TEMPORARY_CUSTOM_CARGO_DECLARATIONS
            = CUSTOM_CARGO_DECLARATIONS.as("temporary_custom_cargo_declarations");
    protected static final Field<Integer> ACCEPTANCE_TO_COMMISSION_COUNT
            = field("acceptance_to_commission_count", Integer.class);
    protected static final Field<BigDecimal> NET_VOLUME = field("net_volume", BigDecimal.class);
    protected static final Field<BigDecimal> VALUE = field("value", BigDecimal.class);

    protected static Condition buildCondition(PlanBatchSearchCriteria searchCriteria,
                                              Table<? extends Record> availableMtrClasses,
                                              Select<? extends Record> lastUnloadOrders,
                                              Field<String> defaultStatus,
                                              Field<String> currentRequestStatus,
                                              Field<String> currentPaymentAssignmentRequestStatus,
                                              Field<String> currentRouteTelegramRequestStatus) {
        Condition condition = buildProducerSalesPlaceRestriction(searchCriteria.getUsername(),
                PLAN_BATCHES.PRODUCER_ID,
                PLAN_BATCHES.SALES_PLACE_ID);

        if (StringUtils.hasText(searchCriteria.getTemplate())) {
            condition = condition.and(buildSearchTemplateCondition(searchCriteria.getTemplate(), lastUnloadOrders));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getPlanBatchTypes())) {
            List<String> planBatchTypesName = searchCriteria.getPlanBatchTypes()
                    .stream()
                    .filter(Objects::nonNull)
                    .map(Enum::name)
                    .collect(Collectors.toList());

            condition = condition.and(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE.in(planBatchTypesName));
        }

        if (searchCriteria.getCargoTypes() != null) {
            List<String> cargoTypes = searchCriteria.getCargoTypes()
                    .stream()
                    .map(Enum::name)
                    .collect(Collectors.toList());
            condition = condition.and(availableMtrClasses.field(CARGO_TYPE).in(cargoTypes));
        }

        if (searchCriteria.getMtrNode() != null) {
            condition = condition.and(PLAN_BATCHES.MATERIAL_ID.eq(searchCriteria.getMtrNode().getId()));
        }

        if (searchCriteria.getOilType() != null) {
            condition = condition.and(PLAN_BATCHES.OIL_TYPE_ID.eq(searchCriteria.getOilType().getId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getProducerIds())) {
            condition = condition.and(PLAN_BATCHES.PRODUCER_ID.in(searchCriteria.getProducerIds()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getBuyerIds())) {
            condition = condition.and(PLAN_BATCHES.CUSTOMER_ID.in(searchCriteria.getBuyerIds()));
        }

        if (searchCriteria.getSupplyDirection() != null) {
            condition = condition.and(PLAN_BATCHES.SUPPLY_DIRECTION_ID.eq(searchCriteria.getSupplyDirection().getId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getSalesPlacesIds())) {
            condition = condition.and(PLAN_BATCHES.SALES_PLACE_ID.in(searchCriteria.getSalesPlacesIds()));
        }

        if (StringUtils.hasText(searchCriteria.getEnlargedDirectionNameTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getEnlargedDirectionNameTemplate());

            condition = condition.and(ENLARGED_DIRECTIONS.NAME.likeIgnoreCase(template));
        }

        val shippingPeriodType = searchCriteria.getShippingPeriodType();

        if (shippingPeriodType == ShippingPeriodType.MONTH
                && searchCriteria.getShippingPeriod() != null) {

            condition = condition.and(PLAN_BATCHES.SHIPPING_PERIOD.eq(searchCriteria.getShippingPeriod().atDay(1)));
        } else if (shippingPeriodType == ShippingPeriodType.PERIOD
                && searchCriteria.getShippingMonthSince() != null
                && searchCriteria.getShippingMonthTill() != null) {

            condition = condition.and(PLAN_BATCHES.SHIPPING_PERIOD
                    .ge(searchCriteria.getShippingMonthSince().atDay(1))
                    .and(PLAN_BATCHES.SHIPPING_PERIOD.le(searchCriteria.getShippingMonthTill().atDay(1))));
        }

        if (searchCriteria.getPurchaseContract() != null) {
            condition = condition.and(
                    PLAN_BATCHES.PURCHASE_CONTRACT_ID.eq(searchCriteria.getPurchaseContract().getId()));
        }

        if (searchCriteria.getSalesContract() != null) {
            condition = condition.and(PLAN_BATCHES.SALES_CONTRACT_ID.eq(searchCriteria.getSalesContract().getId()));
        }

        if (searchCriteria.getShipmentCondition() != null) {
            condition = condition.and(
                    PLAN_BATCHES.SHIPMENT_CONDITION_ID.eq(searchCriteria.getShipmentCondition().getId()));
        }

        if (searchCriteria.getHeadLossCalculated() != null) {
            condition = condition.and(PLAN_BATCHES.HEAD_LOSS_CALCULATED.eq(searchCriteria.getHeadLossCalculated()))
                    .and(BUSINESS_OPERATIONS.TRANSPORTABLE.eq(true));
        }

        List<TransferStatus> transferStatusesCriteria = searchCriteria.getTransferStatuses();
        if (!CollectionUtils.isEmpty(transferStatusesCriteria)) {
            List<String> transferStatuses = transferStatusesCriteria.stream()
                    .map(Enum::name)
                    .collect(Collectors.toList());

            condition = condition.and(coalesce(currentRequestStatus, defaultStatus).in(transferStatuses));
        }

        List<BusinessOperationDto> businessOperationsCriteria = searchCriteria.getBusinessOperations();
        if (!CollectionUtils.isEmpty(businessOperationsCriteria)) {
            List<UUID> businessOperations = businessOperationsCriteria.stream()
                    .map(BusinessOperationDto::getId)
                    .collect(Collectors.toList());

            condition = condition.and(PLAN_BATCHES.BUSINESS_OPERATION_ID.in(businessOperations));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getResourceOwnerIds())) {
            condition = condition.and(PLAN_BATCHES.RESOURCE_OWNER_ID.in(searchCriteria.getResourceOwnerIds()));
        }

        if (searchCriteria.getSubsoilTract() != null) {
            condition = condition.and(buildSubsoilTractCondition(searchCriteria));
        }

        if (searchCriteria.getSubsoilTractsIncluded() != null) {
            condition = condition.and(buildSubsoilTractsIncludedCondition(searchCriteria));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getDeparturePointIds())) {
            condition = condition.and(PLAN_BATCHES.DEPARTURE_POINT_ID.in(searchCriteria.getDeparturePointIds()));
        }

        if (searchCriteria.getMarket() != null) {
            condition = condition.and(PLAN_BATCHES.MARKET.eq(searchCriteria.getMarket().name()));
        }

        if (!searchCriteria.isShowDeleted()) {
            condition = condition.and(PLAN_BATCHES.DELETED.eq(false));
        }

        if (StringUtils.hasText(searchCriteria.getExecutive())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getExecutive());

            condition = condition.and(lastUnloadOrders.field(TRANSPORTATION_ORDERS.EXECUTIVE).likeIgnoreCase(pattern));
        }

        if (StringUtils.hasText(searchCriteria.getNominationPosition())) {
            condition = condition.and(TANKERLOADS.LOADING_ORDER_POSITION
                    .equalIgnoreCase(searchCriteria.getNominationPosition()));
        }

        if (searchCriteria.getPaymentOrderStatus() != null) {
            condition = condition.and(PAYMENT_ASSIGNMENT_STATUSES.PAYMENT_ORDER_STATUS
                    .eq(searchCriteria.getPaymentOrderStatus().name()));
        }

        List<TransferStatus> paymentAssignmentTransferStatuses = searchCriteria.getPaymentAssignmentTransferStatuses();
        if (!CollectionUtils.isEmpty(paymentAssignmentTransferStatuses)) {
            List<String> transferStatuses = convertTransferStatusesEnumsToStrings(paymentAssignmentTransferStatuses);

            condition = condition.and(coalesce(currentPaymentAssignmentRequestStatus,
                    resolveTransferDefaultStatus(paymentAssignmentNumberExists()))
                    .in(transferStatuses));
        }

        List<TransferStatus> routeTelegramTransferStatuses = searchCriteria.getRouteTelegramTransferStatuses();
        if (!CollectionUtils.isEmpty(routeTelegramTransferStatuses)) {
            List<String> transferStatuses = convertTransferStatusesEnumsToStrings(routeTelegramTransferStatuses);

            condition = condition.and(coalesce(currentRouteTelegramRequestStatus,
                    resolveTransferDefaultStatus(routeTelegramNumberExists()))
                    .in(transferStatuses));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getTankerIds())) {
            condition = condition.and(buildTankersCondition(searchCriteria));
        }

        return condition;
    }

    private static Condition paymentAssignmentNumberExists() {
        return SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER.isNotNull();
    }

    private static Condition routeTelegramNumberExists() {
        return SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER.isNotNull();
    }

    private static Field<String> resolveTransferDefaultStatus(Condition condition) {
        return when(condition, TransferStatus.ACTUAL_VERSION_NOT_SENT.name())
                .otherwise(TransferStatus.UNAVAILABLE.name());
    }

    private static List<String> convertTransferStatusesEnumsToStrings(List<TransferStatus> transferStatuses) {
        return transferStatuses.stream()
                .map(Enum::name)
                .collect(Collectors.toList());
    }

    protected static String buildCargoName(Record row, CargoType cargoType) {
        if (cargoType == CargoType.OIL) {
            return row.get(OIL_TYPES.NAME);
        }

        return row.get(MATERIAL_TECHNICAL_RESOURCES.NAME);
    }

    protected static Condition buildSubsoilTractsIncludedCondition(@NonNull PlanBatchSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        return searchCriteria.getSubsoilTractsIncluded()
                ? exists(getRecordsFromPlanBatchSubsoilTractVolumes(condition))
                : notExists(getRecordsFromPlanBatchSubsoilTractVolumes(condition));
    }

    protected static Condition buildSubsoilTractCondition(@NonNull PlanBatchSearchCriteria searchCriteria) {
        Condition condition = PLAN_BATCH_SUBSOIL_TRACT_VOLUMES.SUBSOIL_TRACT_ID
                .eq(searchCriteria.getSubsoilTract().getId());

        return exists(getRecordsFromPlanBatchSubsoilTractVolumes(condition));
    }

    protected static Select<? extends Record> getRecordsFromPlanBatchSubsoilTractVolumes(
            Condition additionalCondition) {

        Condition condition = PLAN_BATCH_SUBSOIL_TRACT_VOLUMES.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID)
                .and(additionalCondition);

        return selectOne()
                .from(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES)
                .where(condition);
    }

    protected static Condition buildSearchTemplateCondition(@NonNull String template,
                                                            Select<? extends Record> lastUnloadOrders) {
        val searchTemplate = QueryUtils.getPatternToLikeCondition(template.strip());

        return (PLAN_BATCHES.ID.cast(String.class).like(searchTemplate))
                .or(PURCHASE_CONTRACTS.REGISTRY_NUMBER.likeIgnoreCase(searchTemplate))
                .or(PURCHASE_CONTRACTS.FULL_NUMBER.likeIgnoreCase(searchTemplate))
                .or(PURCHASE_CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER.likeIgnoreCase(searchTemplate))
                .or(SALES_CONTRACTS.REGISTRY_NUMBER.likeIgnoreCase(searchTemplate))
                .or(SALES_CONTRACTS.FULL_NUMBER.likeIgnoreCase(searchTemplate))
                .or(SALES_CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER.likeIgnoreCase(searchTemplate))
                .or(lastUnloadOrders.field(TRANSPORTATION_ORDERS.NUMBER).likeIgnoreCase(searchTemplate))
                .or(SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER.likeIgnoreCase(searchTemplate))
                .or(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER.likeIgnoreCase(searchTemplate));
    }

    protected static Select<? extends Record> getCurrentRequestStatus() {
        return buildCurrentRequestStatus(PLAN_BATCHES.ID.cast(String.class),
                PLAN_BATCHES.INTEGRATION_VERSION,
                PLAN_BATCH_INTEGRATION_REQUEST_STATUSES,
                DataFlow.PLAN_BATCHES);
    }

    protected static Table<? extends Record> getDefaultRequestStatus() {
        return values(row(TransferStatus.ACTUAL_VERSION_NOT_SENT.name()),
                row(TransferStatus.UNAVAILABLE.name()))
                .as("defaultStatuses", STATUS.getName());
    }

    protected static Condition buildDefaultStatusValuesJoinCondition(Table<? extends Record> defaultStatusValues,
                                                                     PlanBatches planBatches) {
        return defaultStatusValues.field(STATUS).eq(TransferStatus.UNAVAILABLE.name())
                .and(planBatches.READINESS_STATUS.eq(ReadinessStatus.DRAFT.name()))
                .or(defaultStatusValues.field(STATUS).eq(TransferStatus.ACTUAL_VERSION_NOT_SENT.name())
                        .and(planBatches.READINESS_STATUS.ne(ReadinessStatus.DRAFT.name())));
    }

    protected static Select<? extends Record> buildAcceptanceToCommissionActsInfo() {
        val actIdsFilter = selectDistinct(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID)
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                    .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.eq(false));

        return select(count().as(ACCEPTANCE_TO_COMMISSION_COUNT))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .where(TRANSSHIPMENT_ACTS.ID.in(actIdsFilter))
                    .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.COMMISSION_ACCEPTANCE.name()));
    }

    //TODO: refactor by plan batch types
    protected static Select<? extends Record> buildVolumeQuery(ActionType actionType) {
        var gost = TRANSSHIPMENT_ACT_POSITION_AMOUNTS.as("mass_gost");
        var gross = TRANSSHIPMENT_ACT_POSITION_AMOUNTS.as("mass_gross");
        var barrel = TRANSSHIPMENT_ACT_POSITION_AMOUNTS.as("mass_barrel");

        val convertedNetAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);

        return select(sum(convertedNetAmount).as(NET_VOLUME),
                      sum(gost.VALUE).as(MASS_GOST),
                      sum(gross.VALUE).as(MASS_GROSS),
                      sum(barrel.VALUE).as(BARREL_VOLUME))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID))
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .leftJoin(gost)
                    .on(gost.POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                            .and(gost.UOM_ID.eq(select(UOMS.ID)
                                    .from(UOMS)
                                    .where(UOMS.CODE.eq(TON)))))
                .leftJoin(gross)
                    .on(gross.POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                            .and(gross.UOM_ID.eq(select(UOMS.ID)
                                    .from(UOMS)
                                    .where(UOMS.CODE.eq(TON_GROSS)))))
                .leftJoin(barrel)
                    .on(barrel.POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                            .and(barrel.UOM_ID.eq(select(UOMS.ID)
                                    .from(UOMS)
                                    .where(UOMS.CODE.eq(BARREL)))))
                .where(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                    .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                    .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(actionType.name()));
    }

    public static Select<? extends Record> buildGostVolumeQuery(@NonNull ActionType actionType,
                                                                @NonNull Field<Integer> planBatchId) {

        return select(coalesce(sum(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.VALUE), BigDecimal.ZERO).as(MASS_GOST))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(TRANSSHIPMENT_ACT_POSITION_AMOUNTS)
                    .on(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                            .and(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.UOM_ID.eq(select(UOMS.ID)
                                    .from(UOMS)
                                    .where(UOMS.CODE.eq(TON)))))
                .where(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(planBatchId)
                    .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                    .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(actionType.name())));
    }

    protected static CompareStatus buildCompareStatus(BigDecimal massToCompare, BigDecimal quantityOut) {
        return quantityOut != null
                && massToCompare != null
                && quantityOut.compareTo(massToCompare) == 0
                    ? CompareStatus.EQUAL
                    : CompareStatus.UNEQUAL;
    }

    protected static BigDecimal buildNetLeftVolume(BigDecimal planBatchVolume, BigDecimal netVolume) {
        if (netVolume == null) {
            return planBatchVolume;
        }

        BigDecimal netLeftVolume = planBatchVolume.subtract(netVolume);

        return netLeftVolume.signum() < 0
                ? BigDecimal.ZERO
                : netLeftVolume;
    }

    private static Condition buildTankersCondition(@NonNull PlanBatchSearchCriteria searchCriteria) {
        var query = selectOne()
                .from(TANKERLOAD_POSITIONS)
                .join(TANKERLOADS)
                    .on(TANKERLOADS.ID.eq(TANKERLOAD_POSITIONS.TANKERLOAD_ID))
                .where(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID)
                        .and(TANKERLOADS.TANKER_ID.in(searchCriteria.getTankerIds())));
        if (!searchCriteria.isShowDeleted()) {
            query = query.andNot(TANKERLOAD_POSITIONS.DELETED);
        }

        return exists(query);
    }
}
