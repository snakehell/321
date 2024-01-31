package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActsReportQuery;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.ChildDocumentsReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.RouteTelegramNumberReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ShipmentStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.TransshipmentStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.ActionTypeConverter;
import com.icicall.lukoil.superproject.db.converters.ApprovalStatusConverter;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import com.icicall.lukoil.superproject.db.converters.OperationConverter;
import com.icicall.lukoil.superproject.db.converters.TransferStatusConverter;
import com.icicall.lukoil.superproject.db.converters.TransportationTypeConverter;
import com.icicall.lukoil.superproject.db.tables.RouteNodes;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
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
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.common.web.cargomovement.ActionType.COMMISSION_ACCEPTANCE;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_ADDITIONAL_DOCS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.tables.InventoryPositions.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.transshipmentacts.LinkedNextTransshipmentActPositionsView.getLinkedNextTransshipmentActPositions;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CHILD_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DELETED;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MAX_CHILD_DOCUMENT_DATE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MIN_CHILD_DOCUMENT_DATE;
import static com.icicall.lukoil.superproject.db.views.ProducerRestrictionsConditionBuilder.permittedProducersCondition;
import static org.jooq.impl.DSL.boolAnd;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.concat;
import static org.jooq.impl.DSL.countDistinct;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.groupConcatDistinct;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.lower;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.min;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.row;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.values;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActsReportQueryImpl implements TransshipmentActsReportQuery {
    private static final Field<BigDecimal> VOLUME_VALUE = field("volume_value", BigDecimal.class);
    private static final Field<String> VEHICLE_NUMBER = field("vehicle_number", String.class);
    private static final Field<Integer> PRODUCERS_COUNT = field("producer_count", Integer.class);
    private static final Field<String> PRODUCERS = field("producers", String.class);
    private static final Field<Integer> DEPARTURE_POINTS_COUNT = field("departure_points_count", Integer.class);
    private static final Field<String> DEPARTURE_POINTS = field("departure_points", String.class);
    private static final Field<Boolean> ADDITIONAL_DOCUMENTS_EXIST =
            field("additional_documents_exist", Boolean.class);
    private static final Field<String> PB_ROUTE_TELEGRAM_NUMBERS = field("pb_route_telegram_numbers", String.class);
    private static final Field<String> MIN_ROUTE_TELEGRAM_NUMBER = field("min_route_telegram_number", String.class);
    private static final Field<String> MAX_ROUTE_TELEGRAM_NUMBER = field("max_route_telegram_number", String.class);
    private static final Field<String> MARKETS = field("markets", String.class);
    private static final Field<String> CUSTOMS_CARGO_DECLARATIONS = field("customs_cargo_declarations", String.class);
    private static final Field<Boolean> HAS_LINKED_DOCUMENTS = field("has_linked_documents", Boolean.class);

    Jooq jooq;

    @Override
    public List<CargoMovementReportDto> perform(CargoMovementSearchCriteria searchCriteria) {
        val transshipmentPoint = ROUTE_NODES.as("transshipment_point");
        val destinationPoint = ROUTE_NODES.as("destination_point");
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val currentRequestStatus = buildCurrentRequestStatus(TRANSSHIPMENT_ACTS.ID.cast(String.class),
                TRANSSHIPMENT_ACTS.APPROVAL_STATUS_TIMESTAMP,
                TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES,
                DataFlow.ACTS);
        val defaultStatusValues = values(row(TransferStatus.ACTUAL_VERSION_NOT_SENT.name()),
                row(TransferStatus.UNAVAILABLE.name()))
                .as("defaultStatuses", STATUS.getName());
        val positionsInfo = buildPositionsInfo();
        val transshipmentInfo = buildTransshipmentInfo();
        val approvalStatusConverter = new ApprovalStatusConverter();
        val operationConverter = new OperationConverter();
        val cargoTypeConverter = new CargoTypeConverter();
        val actionTypeConverter = new ActionTypeConverter();
        val transferStatusConverter = new TransferStatusConverter();
        val transportationTypeConverter = new TransportationTypeConverter();
        val linkedNextTransshipmentActPositions = getLinkedNextTransshipmentActPositions(TRANSSHIPMENT_ACTS.ID);
        val deletionInfo = buildDeletionInfo(TRANSSHIPMENT_ACTS.ID);

        return jooq.create()
                .withRecursive(availableMtrClasses)
                .select(TRANSSHIPMENT_ACTS.ID,
                        TRANSSHIPMENT_ACTS.APPROVAL_STATUS,
                        coalesce(currentRequestStatus.field(STATUS), defaultStatusValues.field(STATUS)).as(STATUS),
                        SHIPMENT_CONDITIONS.ID,
                        SHIPMENT_CONDITIONS.CODE,
                        SHIPMENT_CONDITIONS.NAME,
                        SHIPMENT_CONDITIONS.TRANSPORTATION_TYPE,
                        TANKERS.ID,
                        TRANSSHIPMENT_ACTS.NUMBER,
                        TRANSSHIPMENT_ACTS.DATE,
                        availableMtrClasses.field(CARGO_TYPE),
                        MATERIAL_TECHNICAL_RESOURCES.ID,
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        TRANSSHIPMENT_ACT_TYPES.ID,
                        TRANSSHIPMENT_ACT_TYPES.NAME,
                        TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE,
                        TRANSSHIPMENT_ACTS.OPERATION,
                        TRANSSHIPMENT_ACTS.VALUE,
                        TRANSSHIPMENT_ACTS.DOCUMENT_VALUE,
                        UOMS.CODE,
                        CONTRACTS.ID,
                        CONTRACTS.FULL_NUMBER,
                        CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER,
                        CONTRACT_POSITIONS.ID,
                        coalesce(TANKERS.NAME, TRANSSHIPMENT_ACTS.VEHICLE_NUMBER).as(VEHICLE_NUMBER),
                        transshipmentPoint.ID,
                        transshipmentPoint.CODE,
                        transshipmentPoint.NAME,
                        when(positionsInfo.field(DEPARTURE_POINTS_COUNT).le(2), positionsInfo.field(DEPARTURE_POINTS))
                                .otherwise("...").as(DEPARTURE_POINTS),
                        destinationPoint.ID,
                        destinationPoint.CODE,
                        destinationPoint.NAME,
                        when(positionsInfo.field(PRODUCERS_COUNT).le(2), positionsInfo.field(PRODUCERS))
                                .otherwise("...").as(PRODUCERS),
                        transshipmentInfo.field(VOLUME_VALUE),
                        transshipmentInfo.field(CHILD_DOCUMENTS),
                        transshipmentInfo.field(MIN_CHILD_DOCUMENT_DATE),
                        transshipmentInfo.field(MAX_CHILD_DOCUMENT_DATE),
                        field(exists(checkAdditionalDocumentsExist())).as(ADDITIONAL_DOCUMENTS_EXIST),
                        positionsInfo.field(PB_ROUTE_TELEGRAM_NUMBERS),
                        positionsInfo.field(MIN_ROUTE_TELEGRAM_NUMBER),
                        positionsInfo.field(MAX_ROUTE_TELEGRAM_NUMBER),
                        positionsInfo.field(CUSTOMS_CARGO_DECLARATIONS),
                        field(exists(linkedNextTransshipmentActPositions)).as(HAS_LINKED_DOCUMENTS),
                        deletionInfo.field(DELETED))
                .from(TRANSSHIPMENT_ACTS)
                .join(SHIPMENT_CONDITIONS).on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(TRANSSHIPMENT_ACTS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .join(transshipmentPoint).on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(transshipmentPoint.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .leftJoin(destinationPoint).on(TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID.eq(destinationPoint.ID))
                .leftJoin(TANKERS).on(TRANSSHIPMENT_ACTS.TANKER_ID.eq(TANKERS.ID))
                .leftJoin(UOMS).on(TRANSSHIPMENT_ACTS.UOM_ID.eq(UOMS.ID))
                .leftJoin(CONTRACTS).on(TRANSSHIPMENT_ACTS.SALES_ORDER_ID.eq(CONTRACTS.ID))
                .leftJoin(CONTRACT_POSITIONS).on(TRANSSHIPMENT_ACTS.SALES_ORDER_POSITION_ID.eq(CONTRACT_POSITIONS.ID))
                .outerApply(positionsInfo)
                .outerApply(transshipmentInfo)
                .crossApply(deletionInfo)
                .join(defaultStatusValues).on(
                        (defaultStatusValues.field(STATUS).eq(TransferStatus.UNAVAILABLE.name())
                                .and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS.eq(ApprovalStatus.DRAFT.name())))
                                .or(defaultStatusValues.field(STATUS).eq(TransferStatus.ACTUAL_VERSION_NOT_SENT.name())
                                        .and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS.notEqual(ApprovalStatus.DRAFT.name()))))
                .outerApply(currentRequestStatus)
                .where(buildCondition(searchCriteria,
                        availableMtrClasses,
                        positionsInfo,
                        defaultStatusValues.field(STATUS),
                        currentRequestStatus.field(STATUS),
                        deletionInfo.field(DELETED)))
                .fetch(r -> {
                    String uomCode = r.get(UOMS.CODE);
                    BigDecimal volume = Optional.ofNullable(r.get(TRANSSHIPMENT_ACTS.VALUE))
                            .map(v -> v.multiply(getConversionRate(uomCode, TON)))
                            .orElse(BigDecimal.ZERO);
                    BigDecimal transshipmentVolume = Optional.ofNullable(r.get(transshipmentInfo.field(VOLUME_VALUE)))
                            .orElse(BigDecimal.ZERO);
                    BigDecimal remains = volume.subtract(transshipmentVolume);
                    Operation operation = r.get(TRANSSHIPMENT_ACTS.OPERATION, operationConverter);

                    TransshipmentActTypeDto actType = buildTransshipmentActType(r, actionTypeConverter);

                    ReportDataType dataType = actType.getActionType() == ActionType.RECEIPT
                            ? ReportDataType.RECEIPT_TRANSSHIPMENT
                            : ReportDataType.TRANSSHIPMENT;

                    RouteTelegramNumberReportDto routeTelegram = RouteTelegramNumberReportDto.builder()
                            .fullNumber(r.get(PB_ROUTE_TELEGRAM_NUMBERS))
                            .minNumber(r.get(MIN_ROUTE_TELEGRAM_NUMBER))
                            .maxNumber(r.get(MAX_ROUTE_TELEGRAM_NUMBER))
                            .build();

                    ChildDocumentsReportDto childDocuments = ChildDocumentsReportDto.builder()
                            .documentsInfo(r.get(transshipmentInfo.field(CHILD_DOCUMENTS)))
                            .minDocumentDate(r.get(transshipmentInfo.field(MIN_CHILD_DOCUMENT_DATE)))
                            .maxDocumentDate(r.get(transshipmentInfo.field(MAX_CHILD_DOCUMENT_DATE)))
                            .build();

                    return CargoMovementReportDto.builder()
                            .id(r.get(TRANSSHIPMENT_ACTS.ID))
                            .approvalStatus(r.get(TRANSSHIPMENT_ACTS.APPROVAL_STATUS, approvalStatusConverter))
                            .actType(buildTransshipmentActType(r, actionTypeConverter))
                            .transferStatus(r.get(STATUS, transferStatusConverter))
                            .dataType(dataType)
                            .shipmentCondition(buildShipmentCondition(r, transportationTypeConverter))
                            .tankerId(r.get(TANKERS.ID))
                            .number(r.get(TRANSSHIPMENT_ACTS.NUMBER))
                            .date(r.get(TRANSSHIPMENT_ACTS.DATE))
                            .cargoType(r.get(availableMtrClasses.field(CARGO_TYPE), cargoTypeConverter))
                            .mtrId(r.get(MATERIAL_TECHNICAL_RESOURCES.ID))
                            .mtrName(r.get(MATERIAL_TECHNICAL_RESOURCES.NAME))
                            .operation(operation)
                            .volume(volume)
                            .documentValue(r.get(TRANSSHIPMENT_ACTS.DOCUMENT_VALUE))
                            .salesOrder(buildSalesOrder(r))
                            .salesOrderPositionsId(r.get(CONTRACT_POSITIONS.ID))
                            .vehicleNumber(r.get(VEHICLE_NUMBER))
                            .operationPoint(buildRouteNode(r, transshipmentPoint))
                            .shipmentPointName(r.get(DEPARTURE_POINTS))
                            .destinationPoint(buildRouteNode(r, destinationPoint))
                            .manufacturerName(r.get(PRODUCERS))
                            .additionalDocumentsExist(r.get(ADDITIONAL_DOCUMENTS_EXIST))
                            .routeTelegramNumbers(routeTelegram)
                            .customsCargoDeclaration(r.get(positionsInfo.field(CUSTOMS_CARGO_DECLARATIONS)))
                            .hasLinkedDocuments(r.get(HAS_LINKED_DOCUMENTS))
                            .deleted(r.get(DELETED))
                            .childDocuments(childDocuments)
                            .remains(remains)
                            .build();
                });
    }

    private Select<? extends Record> buildPositionsInfo() {
        val previousAct = TRANSSHIPMENT_ACTS.as("previous_act");
        val positionDeparturePointId = coalesce(previousAct.TRANSSHIPMENT_POINT_ID,
                PLAN_BATCHES.DEPARTURE_POINT_ID,
                SHIPMENTS.DEPARTURE_STATION_ID);

        return select(countDistinct(COUNTERPARTIES.ID).as(PRODUCERS_COUNT),
                    groupConcatDistinct(COUNTERPARTIES.NAME).separator(System.lineSeparator()).as(PRODUCERS),
                    countDistinct(ROUTE_NODES.ID).as(DEPARTURE_POINTS_COUNT),
                    groupConcatDistinct(ROUTE_NODES.NAME).separator(System.lineSeparator()).as(DEPARTURE_POINTS),
                    groupConcatDistinct(SHIPMENTS.SALES_MARKET).separator("; ").as(MARKETS),
                    min(TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_NUMBER).as(MIN_ROUTE_TELEGRAM_NUMBER),
                    max(TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_NUMBER).as(MAX_ROUTE_TELEGRAM_NUMBER),
                    groupConcatDistinct(TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_NUMBER)
                        .orderBy(TRANSPORTATION_ORDERS.ROUTE_TELEGRAM_NUMBER)
                        .separator("; ")
                        .as(PB_ROUTE_TELEGRAM_NUMBERS),
                    groupConcatDistinct(TRANSSHIPMENT_ACT_POSITIONS.CUSTOMS_CARGO_DECLARATION)
                        .separator("; ")
                        .as(CUSTOMS_CARGO_DECLARATIONS))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .leftJoin(SHIPMENTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .leftJoin(PLAN_BATCHES)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .leftJoin(TRANSPORTATION_ORDERS)
                    .on(PLAN_BATCHES.TRANSPORTATION_ORDER_ID.eq(TRANSPORTATION_ORDERS.ID))
                .leftJoin(COUNTERPARTIES)
                    .on(coalesce(PLAN_BATCHES.PRODUCER_ID, SHIPMENTS.REFINERY_ID).eq(COUNTERPARTIES.ID))
                .leftJoin(previousAct)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(previousAct.ID))
                .leftJoin(ROUTE_NODES)
                    .on(positionDeparturePointId.eq(ROUTE_NODES.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID));
    }

    private Select<? extends Record> buildTransshipmentInfo() {
        val nextActs = TRANSSHIPMENT_ACTS.as("next_act");
        val nextActPositions = TRANSSHIPMENT_ACT_POSITIONS.as("next_act_positions");
        val nextActTypes = TRANSSHIPMENT_ACT_TYPES.as("next_act_types");
        val convertedPositionAmount =
                when(UOMS.CODE.eq(KG), nextActPositions.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(nextActPositions.VALUE);

        return select(sum(convertedPositionAmount).as(VOLUME_VALUE),
                groupConcatDistinct(concat(
                        nextActs.NUMBER,
                        inline(" от "),
                        field("to_char({0}, 'DD.MM.YYYY')", nextActs.DATE)))
                        .separator("; ").as(CHILD_DOCUMENTS),
                min(nextActs.DATE).as(MIN_CHILD_DOCUMENT_DATE),
                max(nextActs.DATE).as(MAX_CHILD_DOCUMENT_DATE))
                .from(nextActPositions)
                .join(nextActs)
                    .on(nextActPositions.ACT_ID.eq(nextActs.ID))
                .join(nextActTypes)
                    .on(nextActs.TRANSSHIPMENT_ACT_TYPE_ID.eq(nextActTypes.ID))
                .join(UOMS)
                    .on(nextActPositions.UOM_ID.eq(UOMS.ID))
                .where(nextActPositions.PREVIOUS_ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                    .and(nextActPositions.DELETED.isFalse())
                    .and(nextActTypes.ACTION_TYPE.notEqual(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE))
                    .and(nextActTypes.ACTION_TYPE.notEqual(COMMISSION_ACCEPTANCE.name()))
                    .and(nextActTypes.OUTSIDE.isFalse());
    }

    private Select<? extends Record> checkAdditionalDocumentsExist() {
        return selectOne()
                .from(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS)
                .where(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID));
    }

    private static Select<? extends Record> buildDeletionInfo(@NotNull Field<UUID> actId) {
        return select(boolAnd(TRANSSHIPMENT_ACT_POSITIONS.DELETED).as(DELETED))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(actId));
    }

    private Condition buildCondition(CargoMovementSearchCriteria searchCriteria,
                                     Table<? extends Record> availableMtrClasses,
                                     Select<? extends Record> positionsInfo,
                                     Field<String> defaultStatus,
                                     Field<String> currentRequestStatus,
                                     Field<Boolean> deleted) {
        Condition condition = buildReportDataTypeCondition(searchCriteria.getReportDataType());

        if (searchCriteria.getCargoType() != null) {
            condition =
                    condition.and(availableMtrClasses.field(CARGO_TYPE).eq(searchCriteria.getCargoType().name()));
        }

        if (searchCriteria.getMtrNode() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.MATERIAL_ID.eq(searchCriteria.getMtrNode().getId()));
        }

        if (searchCriteria.getShipmentCondition() != null) {
            condition = condition.and(
                    TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(searchCriteria.getShipmentCondition().getId()));
        }

        if (searchCriteria.getTanker() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.TANKER_ID.eq(searchCriteria.getTanker().getId()));
        }

        if (searchCriteria.getSalesMarket() != null) {
            condition = condition.and(positionsInfo.field(MARKETS).contains(searchCriteria.getSalesMarket().name()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getVehicleNumbers())) {
            val vehicleNumbers = searchCriteria.getVehicleNumbers()
                    .stream()
                    .map(s -> s.trim().toLowerCase())
                    .distinct()
                    .collect(Collectors.toList());

            condition = condition.and(
                    lower(TRANSSHIPMENT_ACTS.VEHICLE_NUMBER).in(vehicleNumbers));
        }

        if (searchCriteria.getOperation() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.OPERATION.eq(searchCriteria.getOperation().name()));
        }

        if (searchCriteria.getSinceDate() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.ge(searchCriteria.getSinceDate()));
        }

        if (searchCriteria.getTillDate() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.le(searchCriteria.getTillDate()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            val idsFilter = searchCriteria.getIds();
            if (idsFilter.size() == 1) {
                val idTemplate = QueryUtils.getPatternToLikeCondition(idsFilter.get(0).trim());
                condition = condition.and(TRANSSHIPMENT_ACTS.ID.cast(String.class).likeIgnoreCase(idTemplate));
            } else {
                val ids = idsFilter.stream()
                        .map(s -> s.trim().toLowerCase())
                        .distinct()
                        .collect(Collectors.toList());
                condition = condition.and(TRANSSHIPMENT_ACTS.ID.cast(String.class).in(ids));
            }
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getDocumentNumbers())) {
            val documentNumbersFilter = searchCriteria.getDocumentNumbers();

            if (documentNumbersFilter.size() == 1) {
                val documentNumberTemplate = QueryUtils.getPatternToLikeCondition(documentNumbersFilter.get(0).trim());
                condition = condition.and(TRANSSHIPMENT_ACTS.NUMBER.likeIgnoreCase(documentNumberTemplate));
            } else {
                val documentNumbers = documentNumbersFilter.stream()
                        .map(s -> s.trim().toLowerCase())
                        .distinct()
                        .collect(Collectors.toList());
                condition = condition.and(lower(TRANSSHIPMENT_ACTS.NUMBER).in(documentNumbers));
            }
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getSalesOrderNumbers())) {
            val salesOrderNumberFilter = searchCriteria.getSalesOrderNumbers();

            if (salesOrderNumberFilter.size() == 1) {
                val salesOrderNumberTemplate = QueryUtils
                        .getPatternToLikeCondition(salesOrderNumberFilter.get(0).trim());
                condition = condition.and(CONTRACTS.FULL_NUMBER.likeIgnoreCase(salesOrderNumberTemplate)
                        .or(CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER.likeIgnoreCase(salesOrderNumberTemplate)));
            } else {
                val salesOrderNumber = salesOrderNumberFilter.stream()
                        .map(number -> number.trim().toLowerCase())
                        .distinct()
                        .collect(Collectors.toList());
                condition = condition.and(lower(CONTRACTS.FULL_NUMBER).in(salesOrderNumber)
                        .or(lower(CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER).in(salesOrderNumber)));
            }
        }

        if (searchCriteria.getOperationPoint() != null) {
            condition = condition.and(
                    TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(searchCriteria.getOperationPoint().getId()));
        }

        if (searchCriteria.getDestinationPoint() != null) {
            condition = condition.and(
                    TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID.eq(searchCriteria.getDestinationPoint().getId()));
        }

        List<TransshipmentActTypeDto> transshipmentActTypeCriteria = searchCriteria.getTransshipmentActTypes();
        if (!CollectionUtils.isEmpty(transshipmentActTypeCriteria)) {
            List<UUID> transshipmentActTypes = transshipmentActTypeCriteria.stream()
                    .map(TransshipmentActTypeDto::getId)
                    .collect(Collectors.toList());

            condition = condition.and(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.in(transshipmentActTypes));
        }

        List<TransferStatus> transferStatusesCriteria = searchCriteria.getTransferStatuses();
        if (!CollectionUtils.isEmpty(transferStatusesCriteria)) {
            List<String> transferStatuses = transferStatusesCriteria.stream()
                    .map(Enum::name)
                    .collect(Collectors.toList());

            condition = condition.and(coalesce(currentRequestStatus, defaultStatus).in(transferStatuses));
        }

        if (!searchCriteria.isShowDeleted()) {
            condition = condition.and(deleted.eq(false));
        }

        if (searchCriteria.getApprovalStatus() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS
                    .eq(searchCriteria.getApprovalStatus().name()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getShipmentStatuses())
                && searchCriteria.getShipmentStatuses().size() == 1) {
            condition = condition.and(buildShipmentStatusesCondition(searchCriteria));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getTransshipmentStatuses())) {
            condition = condition.and(buildTransshipmentStatusesCondition(searchCriteria));
        }

        condition = condition.and(addPositionCondition(searchCriteria));

        return condition;
    }

    public Condition addPositionCondition(CargoMovementSearchCriteria searchCriteria) {
        Condition condition = TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID);

        condition = condition.and(permittedProducersCondition(
                searchCriteria.getUsername(),
                coalesce(SHIPMENTS.REFINERY_ID, INVENTORY_POSITIONS.REFINERY_ID, PLAN_BATCHES.PRODUCER_ID)));

        if (searchCriteria.getOilType() != null) {
            condition = condition.and(PLAN_BATCHES.OIL_TYPE_ID.eq(searchCriteria.getOilType().getId()));
        }

        if (searchCriteria.getManufacturer() != null) {
            condition = condition.and(
                    coalesce(SHIPMENTS.REFINERY_ID, PLAN_BATCHES.PRODUCER_ID)
                            .eq(searchCriteria.getManufacturer().getId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getRouteTelegrams())) {
            val routeTelegramsFilter = searchCriteria.getRouteTelegrams();
            if (routeTelegramsFilter.size() == 1) {
                val routeTelegramTemplate = QueryUtils.getPatternToLikeCondition(routeTelegramsFilter.get(0).trim());
                condition = condition.and(PB_ROUTE_TELEGRAM_NUMBERS.likeIgnoreCase(routeTelegramTemplate));
            } else {
                val routeTelegrams = routeTelegramsFilter.stream()
                        .map(s -> s.trim().toLowerCase())
                        .distinct()
                        .collect(Collectors.toList());
                condition = condition.and(lower(PB_ROUTE_TELEGRAM_NUMBERS).in(routeTelegrams));
            }
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getShipmentDocumentNumbers())) {
            val shipmentDocumentNumbersFilter = searchCriteria.getShipmentDocumentNumbers();

            if (shipmentDocumentNumbersFilter.size() == 1) {
                val shipmentDocumentNumberTemplate =
                        QueryUtils.getPatternToLikeCondition(shipmentDocumentNumbersFilter.get(0).trim());
                condition = condition.and(SHIPMENTS.WAYBILL_NUMBER.likeIgnoreCase(shipmentDocumentNumberTemplate));
            } else {
                val shipmentDocumentNumbers = shipmentDocumentNumbersFilter.stream()
                        .map(s -> s.trim().toLowerCase())
                        .distinct()
                        .collect(Collectors.toList());
                condition = condition.and(lower(SHIPMENTS.WAYBILL_NUMBER).in(shipmentDocumentNumbers));
            }
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getShipmentVehicleNumbers())) {
            val shipmentVehicleNumbers = searchCriteria.getShipmentVehicleNumbers()
                    .stream()
                    .map(s -> s.trim().toLowerCase())
                    .distinct()
                    .collect(Collectors.toList());

            condition = condition.and(lower(SHIPMENTS.VEHICLE_NUMBER).in(shipmentVehicleNumbers));
        }

        if (searchCriteria.getDeparturePoint() != null) {
            condition = condition.and(
                    coalesce(SHIPMENTS.DEPARTURE_STATION_ID, PLAN_BATCHES.DEPARTURE_POINT_ID)
                            .eq(searchCriteria.getDeparturePoint().getId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getPlanBatches())) {
            val planBatchesFilter = searchCriteria.getPlanBatches();
            if (planBatchesFilter.size() == 1) {
                val planBatchTemplate = QueryUtils.getPatternToLikeCondition(planBatchesFilter.get(0).trim());
                condition = condition.and(PLAN_BATCHES.ID.cast(String.class)
                        .like(planBatchTemplate));
            } else {
                val planBatches = planBatchesFilter.stream()
                        .map(s -> s.trim())
                        .distinct()
                        .collect(Collectors.toList());
                condition = condition.and(PLAN_BATCHES.ID.cast(String.class).in(planBatches));
            }
        }

        if (StringUtils.hasText(searchCriteria.getCustomsCargoDeclaration())) {
            val customsCargoDeclarationTemplate =
                    QueryUtils.getPatternToLikeCondition(searchCriteria.getCustomsCargoDeclaration().trim());

            condition = condition.and(TRANSSHIPMENT_ACT_POSITIONS.CUSTOMS_CARGO_DECLARATION
                    .likeIgnoreCase(customsCargoDeclarationTemplate));
        }

        return exists(selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .leftJoin(SHIPMENTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .leftJoin(PLAN_BATCHES)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .leftJoin(INVENTORY_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID))
                .where(condition));
    }

    private Condition buildReportDataTypeCondition(ReportDataType reportDataType) {
        if (reportDataType == ReportDataType.RECEIPT_TRANSSHIPMENT) {
            return TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name());
        } else if (reportDataType == ReportDataType.TRANSSHIPMENT) {
            return TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.notEqual(ActionType.RECEIPT.name());
        }

        return noCondition();
    }

    private Condition buildShipmentStatusesCondition(CargoMovementSearchCriteria searchCriteria) {
        List<ShipmentStatus> shipmentStatuses = searchCriteria.getShipmentStatuses();
        Condition condition = noCondition();

        if (shipmentStatuses.contains(ShipmentStatus.ACCEPTED)) {
            return VOLUME_VALUE.isNotNull();
        } else if (shipmentStatuses.contains(ShipmentStatus.ON_THE_WAY)) {
            return VOLUME_VALUE.isNull();
        }

        return condition;
    }

    /**
     * Данный метод сравнивает массу самого акта(actVolume), а также сумму масс позиций актов следующего
     * плеча(nextPositionsVolume).
     *     Акт считается отгруженным полностью(TransshipmentStatus.COMPLETELY), если данные массы равны;
     *     Акт считается отгруженным частично(TransshipmentStatus.PARTLY),
     * если масса позиций больше нуля и меньше, чем масса акта;
     *     Акт считается не отгруженным(TransshipmentStatus.NOT_TRANSSHIPPED),
     * если масса позиций отсутсвует или равна нулю.
     */
    private Condition buildTransshipmentStatusesCondition(CargoMovementSearchCriteria searchCriteria) {
        List<TransshipmentStatus> transshipmentStatuses = searchCriteria.getTransshipmentStatuses();
        Condition condition = noCondition();

        Field<BigDecimal> actVolume = coalesce(
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACTS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACTS.VALUE), BigDecimal.ZERO);

        Field<BigDecimal> nextPositionsVolume = coalesce(VOLUME_VALUE, BigDecimal.ZERO);

        if (transshipmentStatuses.contains(TransshipmentStatus.COMPLETELY)) {
            condition = condition.or(nextPositionsVolume.eq(actVolume));
        }

        if (transshipmentStatuses.contains(TransshipmentStatus.PARTLY)) {
            condition = condition.or(
                    nextPositionsVolume.gt(BigDecimal.ZERO).and(nextPositionsVolume.lt(actVolume)));
        }

        if (transshipmentStatuses.contains(TransshipmentStatus.NOT_TRANSSHIPPED)) {
            condition = condition.or(
                    nextPositionsVolume.eq(BigDecimal.ZERO));
        }

        return condition;
    }

    private TransshipmentActTypeDto buildTransshipmentActType(Record record, ActionTypeConverter converter) {
        return TransshipmentActTypeDto.builder()
                .id(record.get(TRANSSHIPMENT_ACT_TYPES.ID))
                .name(record.get(TRANSSHIPMENT_ACT_TYPES.NAME))
                .actionType(record.get(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE, converter))
                .build();
    }

    private ShipmentConditionDto buildShipmentCondition(Record record, TransportationTypeConverter converter) {
        return ShipmentConditionDto.builder()
                .id(record.get(SHIPMENT_CONDITIONS.ID))
                .code(record.get(SHIPMENT_CONDITIONS.CODE))
                .name(record.get(SHIPMENT_CONDITIONS.NAME))
                .transportationType(record.get(SHIPMENT_CONDITIONS.TRANSPORTATION_TYPE, converter))
                .build();
    }

    private ContractDto buildSalesOrder(Record record) {
        return ContractDto.builder()
                .id(record.get(CONTRACTS.ID))
                .fullNumber(record.get(CONTRACTS.FULL_NUMBER))
                .additionalAgreementNumber(record.get(CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER))
                .build();
    }

    private RouteNodeDto buildRouteNode(Record record, RouteNodes routeNodes) {
        UUID routeNodeId = record.get(routeNodes.ID);
        if (routeNodeId != null) {
            return RouteNodeDto.builder()
                    .id(routeNodeId)
                    .code(record.get(routeNodes.CODE))
                    .name(record.get(routeNodes.NAME))
                    .build();
        }
        return null;
    }
}
