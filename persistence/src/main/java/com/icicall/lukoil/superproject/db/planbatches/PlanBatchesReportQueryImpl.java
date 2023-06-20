package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchesReportQuery;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.ApprovalStatusConverter;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import com.icicall.lukoil.superproject.db.converters.TransportationOrderTypeConverter;
import com.icicall.lukoil.superproject.db.tables.Contracts;
import com.icicall.lukoil.superproject.db.tables.TransportationOrders;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.DatePart;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Record4;
import org.jooq.Select;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SUPPLY_DIRECTIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectDistinct;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.trunc;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchesReportQueryImpl implements PlanBatchesReportQuery {
    private static final Field<BigDecimal> VALUE = field("value", BigDecimal.class);
    private static final Field<Integer> MAX_SERIAL_NUMBER = field("max_serial_number", Integer.class);
    private static final Contracts PURCHASE_CONTRACTS = CONTRACTS.as("purchase_contracts");
    private static final Contracts SALES_CONTRACTS = CONTRACTS.as("sales_contracts");
    private static final Contracts SALES_ORDERS = CONTRACTS.as("sales_orders");
    private static final Contracts TRANSPORTATION_CONTRACTS = CONTRACTS.as("transportation_contracts");
    private static final TransportationOrders LAST_UNLOADED_ORDERS = TRANSPORTATION_ORDERS.as("last_unloaded_orders");

    Jooq jooq;

    @Override
    public List<PlanBatchReportDto> perform(PlanBatchSearchCriteria searchCriteria) {
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val volumeAmount = buildVolumeAmount(KsssCodeConstants.Uom.TON);
        val cargoTypeConverter = new CargoTypeConverter();
        val approvalStatusConverter = new ApprovalStatusConverter();
        val transportationOrderTypeConverter = new TransportationOrderTypeConverter();

        var lastUnloadedOrdersTable = getLastUnloadedOrdersTable();

        var query = jooq.create()
                .withRecursive(availableMtrClasses)
                .select(PLAN_BATCHES.ID,
                        BUSINESS_OPERATIONS.CODE,
                        COUNTERPARTIES.NAME,
                        SUPPLY_DIRECTIONS.NAME,
                        ROUTE_NODES.NAME,
                        PLAN_BATCHES.SHIPPING_PERIOD,
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        OIL_TYPES.NAME,
                        PLAN_BATCHES.QUANTITY_NET,
                        volumeAmount.field(VALUE),
                        PURCHASE_CONTRACTS.ID,
                        PURCHASE_CONTRACTS.REGISTRY_NUMBER,
                        PURCHASE_CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER,
                        SALES_CONTRACTS.ID,
                        SALES_CONTRACTS.REGISTRY_NUMBER,
                        SALES_CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER,
                        SALES_ORDERS.ID,
                        SALES_ORDERS.REGISTRY_NUMBER,
                        SALES_ORDERS.ADDITIONAL_AGREEMENT_NUMBER,
                        SHIPMENT_CONDITIONS.NAME,
                        PLAN_BATCHES.APPROVAL_STATUS,
                        TRANSPORTATION_CONTRACTS.ID,
                        TRANSPORTATION_CONTRACTS.REGISTRY_NUMBER,
                        TRANSPORTATION_CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER,
                        TRANSPORTATION_ORDERS.NUMBER,
                        TRANSPORTATION_ORDERS.PAYMENT_ASSIGNMENT_NUMBER,
                        TRANSPORTATION_ORDERS.PAYMENT_ASSIGNMENT_DATE,
                        TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_NUMBER,
                        TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_DATE,
                        availableMtrClasses.field(CARGO_TYPE),
                        lastUnloadedOrdersTable.field(LAST_UNLOADED_ORDERS.ID),
                        lastUnloadedOrdersTable.field(MAX_SERIAL_NUMBER),
                        lastUnloadedOrdersTable.field(LAST_UNLOADED_ORDERS.TRANSPORTATION_ORDER_TYPE))
                .from(PLAN_BATCHES)
                .join(BUSINESS_OPERATIONS).on(PLAN_BATCHES.BUSINESS_OPERATION_ID.eq(BUSINESS_OPERATIONS.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(PLAN_BATCHES.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .leftJoin(TRANSPORTATION_CONTRACTS)
                    .on(PLAN_BATCHES.TRANSPORTATION_CONTRACT_ID.eq(TRANSPORTATION_CONTRACTS.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .leftJoin(COUNTERPARTIES).on(PLAN_BATCHES.PRODUCER_ID.eq(COUNTERPARTIES.ID))
                .leftJoin(PURCHASE_CONTRACTS).on(PLAN_BATCHES.PURCHASE_CONTRACT_ID.eq(PURCHASE_CONTRACTS.ID))
                .leftJoin(SALES_CONTRACTS).on(PLAN_BATCHES.SALES_CONTRACT_ID.eq(SALES_CONTRACTS.ID))
                .leftJoin(SALES_ORDERS).on(PLAN_BATCHES.SALES_ORDER_ID.eq(SALES_ORDERS.ID))
                .leftJoin(SHIPMENT_CONDITIONS).on(PLAN_BATCHES.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .leftJoin(SUPPLY_DIRECTIONS).on(PLAN_BATCHES.SUPPLY_DIRECTION_ID.eq(SUPPLY_DIRECTIONS.ID))
                .leftJoin(ROUTE_NODES).on(PLAN_BATCHES.DESTINATION_POINT_ID.eq(ROUTE_NODES.ID))
                .leftJoin(OIL_TYPES).on(PLAN_BATCHES.OIL_TYPE_ID.eq(OIL_TYPES.ID))
                .leftJoin(TRANSPORTATION_ORDERS).on(PLAN_BATCHES.TRANSPORTATION_ORDER_ID.eq(TRANSPORTATION_ORDERS.ID))
                .leftJoin(lastUnloadedOrdersTable)
                    .on(lastUnloadedOrdersTable.field(LAST_UNLOADED_ORDERS.PLAN_BATCH_ID).eq(PLAN_BATCHES.ID))
                .outerApply(volumeAmount)
                .where(buildCondition(searchCriteria, availableMtrClasses));

        return query.fetch(
                r -> convert(r,
                        availableMtrClasses,
                        volumeAmount,
                        cargoTypeConverter,
                        approvalStatusConverter,
                        transportationOrderTypeConverter,
                        lastUnloadedOrdersTable)
        );
    }

    private Table<Record4<UUID, Integer, Integer, String>> getLastUnloadedOrdersTable() {
        val lastUnloadedOrders = select(
                LAST_UNLOADED_ORDERS.ID,
                LAST_UNLOADED_ORDERS.PLAN_BATCH_ID,
                LAST_UNLOADED_ORDERS.SERIAL_NUMBER,
                max(LAST_UNLOADED_ORDERS.SERIAL_NUMBER).over()
                        .partitionBy(LAST_UNLOADED_ORDERS.PLAN_BATCH_ID)
                        .as(MAX_SERIAL_NUMBER),
                LAST_UNLOADED_ORDERS.CHANGE_NUMBER,
                max(LAST_UNLOADED_ORDERS.CHANGE_NUMBER).over()
                        .partitionBy(LAST_UNLOADED_ORDERS.PLAN_BATCH_ID)
                        .as("max_change_number"),
                LAST_UNLOADED_ORDERS.TRANSPORTATION_ORDER_TYPE)
                .from(LAST_UNLOADED_ORDERS);

        return select(
                lastUnloadedOrders.field(LAST_UNLOADED_ORDERS.ID),
                lastUnloadedOrders.field(LAST_UNLOADED_ORDERS.PLAN_BATCH_ID),
                lastUnloadedOrders.field(MAX_SERIAL_NUMBER),
                lastUnloadedOrders.field(LAST_UNLOADED_ORDERS.TRANSPORTATION_ORDER_TYPE)
        )
                .from(lastUnloadedOrders)
                .where(lastUnloadedOrders.field(LAST_UNLOADED_ORDERS.SERIAL_NUMBER)
                        .eq(lastUnloadedOrders.field(MAX_SERIAL_NUMBER))
                        .and(lastUnloadedOrders.field(LAST_UNLOADED_ORDERS.CHANGE_NUMBER)
                                .eq(lastUnloadedOrders.field("max_change_number", Integer.class))))
                .asTable("last_uploaded_orders");
    }

    private PlanBatchReportDto convert(Record row,
                                       Table<? extends Record> availableMtrClasses,
                                       Select<? extends Record> volumeAmount,
                                       CargoTypeConverter cargoTypeConverter,
                                       ApprovalStatusConverter approvalStatusConverter,
                                       TransportationOrderTypeConverter transportationOrderTypeConverter,
                                       Table<? extends Record> lastUnloadOrders) {
        CargoType cargoType = row.get(availableMtrClasses.field(CARGO_TYPE), cargoTypeConverter);
        PlanBatchType planBatchType = PlanBatchType.getByBusinessOperationCode(row.get(BUSINESS_OPERATIONS.CODE));
        BigDecimal shippedVolume = row.get(volumeAmount.field(VALUE));

        return PlanBatchReportDto.builder()
                .id(row.get(PLAN_BATCHES.ID))
                .planBatchType(planBatchType)
                .producerName(row.get(COUNTERPARTIES.NAME))
                .supplyDirectionName(row.get(SUPPLY_DIRECTIONS.NAME))
                .destinationPointName(row.get(ROUTE_NODES.NAME))
                .shippingPeriod(YearMonth.from(row.get(PLAN_BATCHES.SHIPPING_PERIOD)))
                .cargoName(buildCargoName(row, cargoType))
                .volume(row.get(PLAN_BATCHES.QUANTITY_NET))
                .shippedVolume(shippedVolume)
                .purchaseContract(buildContract(row, PURCHASE_CONTRACTS))
                .salesContract(buildContract(row, SALES_CONTRACTS))
                .salesOrder(buildContract(row, SALES_ORDERS))
                .shipmentConditionName(row.get(SHIPMENT_CONDITIONS.NAME))
                .transportationContract(buildContract(row, TRANSPORTATION_CONTRACTS))
                .transportationOrderNumber(row.get(TRANSPORTATION_ORDERS.NUMBER))
                .paymentAssignmentNumber(row.get(TRANSPORTATION_ORDERS.PAYMENT_ASSIGNMENT_NUMBER))
                .paymentAssignmentDate(row.get(TRANSPORTATION_ORDERS.PAYMENT_ASSIGNMENT_DATE))
                .routeTelegramNumber(row.get(TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_NUMBER))
                .routeTelegramDate(row.get(TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_DATE))
                .approvalStatus(row.get(PLAN_BATCHES.APPROVAL_STATUS, approvalStatusConverter))
                .lastUnloadedOrder(buildLastUnloadedOrder(row, lastUnloadOrders, transportationOrderTypeConverter))
                .build();
    }

    private TransportationOrderDto buildLastUnloadedOrder(Record row,
                                                    Table<? extends Record> lastUnloadOrders,
                                                    TransportationOrderTypeConverter transportationOrderTypeConverter) {
        var lastTransportationOrderId = row.get(lastUnloadOrders.field(LAST_UNLOADED_ORDERS.ID));

        if (lastTransportationOrderId == null) {
            return null;
        }

        return TransportationOrderDto.builder()
                .id(lastTransportationOrderId)
                .changeNumber(row.get(lastUnloadOrders.field(MAX_SERIAL_NUMBER)))
                .transportationOrderType(row.get(lastUnloadOrders.field(LAST_UNLOADED_ORDERS.TRANSPORTATION_ORDER_TYPE),
                        transportationOrderTypeConverter))
                .build();
    }

    private Condition buildCondition(PlanBatchSearchCriteria searchCriteria,
                                     Table<? extends Record> availableMtrClasses) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getTemplate())) {
            condition = condition.and(buildSearchTemplateCondition(searchCriteria.getTemplate()));
        }

        if (searchCriteria.getPlanBatchType() != null) {
            condition = condition.and(BUSINESS_OPERATIONS.CODE.in(searchCriteria.getPlanBatchType().getCodes()));
        }
        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(availableMtrClasses.field(CARGO_TYPE).eq(searchCriteria.getCargoType().name()));
        }
        if (searchCriteria.getMtrNode() != null) {
            condition = condition.and(PLAN_BATCHES.MATERIAL_ID.eq(searchCriteria.getMtrNode().getId()));
        }
        if (searchCriteria.getOilType() != null) {
            condition = condition.and(PLAN_BATCHES.OIL_TYPE_ID.eq(searchCriteria.getOilType().getId()));
        }
        if (searchCriteria.getProducer() != null) {
            condition = condition.and(PLAN_BATCHES.PRODUCER_ID.eq(searchCriteria.getProducer().getId()));
        }
        if (searchCriteria.getSupplyDirection() != null) {
            condition = condition.and(PLAN_BATCHES.SUPPLY_DIRECTION_ID.eq(searchCriteria.getSupplyDirection().getId()));
        }
        if (searchCriteria.getShippingPeriod() != null) {
            condition = condition.and(trunc(PLAN_BATCHES.SHIPPING_PERIOD, DatePart.MONTH)
                    .eq(searchCriteria.getShippingPeriod().atDay(1)));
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

        return condition;
    }

    private Condition buildSearchTemplateCondition(@NonNull String template) {
        val searchTemplate = QueryUtils.getPatternToLikeCondition(template.strip());

        return (PLAN_BATCHES.ID.cast(String.class).like(searchTemplate))
                .or(PURCHASE_CONTRACTS.REGISTRY_NUMBER.likeIgnoreCase(searchTemplate))
                .or(PURCHASE_CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER.likeIgnoreCase(searchTemplate))
                .or(SALES_CONTRACTS.REGISTRY_NUMBER.likeIgnoreCase(searchTemplate))
                .or(SALES_CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER.likeIgnoreCase(searchTemplate))
                .or(TRANSPORTATION_ORDERS.NUMBER.likeIgnoreCase(searchTemplate))
                .or(TRANSPORTATION_ORDERS.PAYMENT_ASSIGNMENT_NUMBER.likeIgnoreCase(searchTemplate))
                .or(TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_NUMBER.likeIgnoreCase(searchTemplate));
    }

    private Select<? extends Record> buildVolumeAmount(String uomCode) {
        return select(sum(TRANSSHIPMENT_ACT_AMOUNTS.VALUE).as(VALUE))
                .from(TRANSSHIPMENT_ACT_AMOUNTS)
                .join(UOMS).on(TRANSSHIPMENT_ACT_AMOUNTS.UOM_ID.eq(UOMS.ID))
                .where(UOMS.CODE.eq(uomCode))
                    .and(TRANSSHIPMENT_ACT_AMOUNTS.TRANSSHIPMENT_ACT_ID.in(
                            selectDistinct(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID).from(TRANSSHIPMENT_ACT_POSITIONS)
                                    .where(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))));
    }

    private ContractDto buildContract(Record row, Contracts contracts) {
        return ContractDto.builder()
                .id(row.get(contracts.ID))
                .registryNumber(row.get(contracts.REGISTRY_NUMBER))
                .additionalAgreementNumber(row.get(contracts.ADDITIONAL_AGREEMENT_NUMBER))
                .build();
    }

    private String buildCargoName(Record row, CargoType cargoType) {
        if (cargoType == CargoType.OIL) {
            return row.get(OIL_TYPES.NAME);
        }

        return row.get(MATERIAL_TECHNICAL_RESOURCES.NAME);
    }
}
