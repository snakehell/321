package com.icicall.lukoil.superproject.db.cargomovement;

import com.icicall.lukoil.superproject.application.cargomovement.TransshipmentActsReportQuery;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.ChildDocumentsReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.LoadingOrdersReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.MassComparisonStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.NominationPositionsReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.RouteTelegramNumberReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.StampDatesReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresources.MaterialTechnicalResourceDto;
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
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Field;
import org.jooq.JSONB;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.BARREL;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON_GROSS;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Routines.getCounterpartyData;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_ADDITIONAL_DOCS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.cargomovement.ChildDocumentsUtils.extractChildDocuments;
import static com.icicall.lukoil.superproject.db.cargomovement.LoadingOrdersInfoView.LOADING_ORDERS;
import static com.icicall.lukoil.superproject.db.cargomovement.LoadingOrdersInfoView.MAX_LOADING_ORDER_DATE;
import static com.icicall.lukoil.superproject.db.cargomovement.LoadingOrdersInfoView.MIN_LOADING_ORDER_DATE;
import static com.icicall.lukoil.superproject.db.cargomovement.LoadingOrdersInfoView.buildLoadingOrdersInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.LoadingOrdersInfoView.collectLoadingOrdersInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.StampDatesInfoView.MAX_STAMP_DATE;
import static com.icicall.lukoil.superproject.db.cargomovement.StampDatesInfoView.MIN_STAMP_DATE;
import static com.icicall.lukoil.superproject.db.cargomovement.StampDatesInfoView.STAMP_DATES;
import static com.icicall.lukoil.superproject.db.cargomovement.StampDatesInfoView.buildStampDatesInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.BUYERS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.CUSTOMS_CARGO_DECLARATIONS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.DEPARTURE_POINTS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.MARKETS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.MAX_ROUTE_TELEGRAM_NUMBER;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.MIN_ROUTE_TELEGRAM_NUMBER;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.PB_ROUTE_TELEGRAM_NUMBERS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.PRODUCERS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.PURCHASE_CONTRACTS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.SALES_CONTRACTS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.SHIPMENTS_CONTRACT;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.TANKERLOADS_DATA;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.VOLUME_VALUE;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildActTankerloads;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildBuyers;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildChildDocuments;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildCondition;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildDeletionInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildManufacturers;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildNominationPositions;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildPositionsInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildPreviousShoulderDeviation;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildShipmentPoints;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.calculateDrainDeviationPercent;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.getBuyers;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.resolveMassComparisonStatus;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.ADDITIONAL_DOCUMENTS_TRANSFER_STATUS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.buildAdditionalDocumentsRequestStatus;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.buildDefaultTransferStatusValues;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.getAdditionalDocumentsTransferStatusField;
import static com.icicall.lukoil.superproject.db.externallinkeddocuments.ExternalLinkedDocumentsView.checkExternalLinkedDocumentsExists;
import static com.icicall.lukoil.superproject.db.transshipmentacts.LinkedNextTransshipmentActPositionsView.getLinkedNextTransshipmentActPositions;
import static com.icicall.lukoil.superproject.db.transshipmentacts.LinkedShortageAllocationsView.getLinkedShortageAllocations;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.buildInspectorPermissionCte;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static com.icicall.lukoil.superproject.db.views.JooqFields.BARREL_VOLUME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DELETED;
import static com.icicall.lukoil.superproject.db.views.JooqFields.HAS_EXTERNAL_LINKED_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GOST;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VEHICLE_NUMBER;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActsReportQueryImpl implements TransshipmentActsReportQuery {
    private static final Field<Boolean> ADDITIONAL_DOCUMENTS_EXIST =
            field("additional_documents_exist", Boolean.class);
    private static final Field<Boolean> HAS_LINKED_DOCUMENTS = field("has_linked_documents", Boolean.class);

    private static final Field<String> TRANSPORT_EVENT_DATES_TRANSFER_STATUS
            = field("transport_event_dates_transfer_status", String.class);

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
        val transportEventDatesTransferStatus = buildCurrentRequestStatus(TRANSSHIPMENT_ACTS.ID.cast(String.class),
                inline(null, LocalDateTime.class),
                TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES,
                DataFlow.ACT_TRANSPORT_EVENT_DATES);
        val defaultStatusValues = buildDefaultTransferStatusValues();
        val actTankerloads = buildActTankerloads(searchCriteria.getReportDataType());
        val additionalDocumentsRequestStatus = buildAdditionalDocumentsRequestStatus(TRANSSHIPMENT_ACTS.ID,
                TRANSSHIPMENT_ACTS.ADDITIONAL_DOCUMENTS_VERSION);
        val additionalDocumentsTransferStatusField =
                getAdditionalDocumentsTransferStatusField(additionalDocumentsRequestStatus);
        val positionsInfo = buildPositionsInfo();
        val childDocumentsDataField = field("child_documents_data", JSONB[].class);
        val childDocuments = buildChildDocuments(TRANSSHIPMENT_ACTS.ID, childDocumentsDataField);
        val previousShoulderDeviation = buildPreviousShoulderDeviation(TRANSSHIPMENT_ACTS.ID);
        val approvalStatusConverter = new ApprovalStatusConverter();
        val operationConverter = new OperationConverter();
        val cargoTypeConverter = new CargoTypeConverter();
        val actionTypeConverter = new ActionTypeConverter();
        val transferStatusConverter = new TransferStatusConverter();
        val transportationTypeConverter = new TransportationTypeConverter();
        val linkedNextTransshipmentActPositions = getLinkedNextTransshipmentActPositions(TRANSSHIPMENT_ACTS.ID);
        val linkedShortageAllocations = getLinkedShortageAllocations(TRANSSHIPMENT_ACTS.ID);
        val deletionInfo = buildDeletionInfo(TRANSSHIPMENT_ACTS.ID);
        val tankerName = TankerNamesView.getTankerNameByDate(TRANSSHIPMENT_ACTS.TANKER_ID, TRANSSHIPMENT_ACTS.DATE);
        val actVolume = when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACTS.VALUE.multiply(getConversionRate(KG, TON)))
                .otherwise(TRANSSHIPMENT_ACTS.VALUE);
        val additionalVolumes = buildAdditionalVolume();
        val loadingOrdersInfo = buildLoadingOrdersInfo();
        val stampDatesInfo = buildStampDatesInfo();
        val inspectorPermissions
                = buildInspectorPermissionCte(searchCriteria.getUserCompanyId(), searchCriteria.getCargoType());
        val salesOrderBuyerData = getCounterpartyData(CONTRACTS.CUSTOMER_ID, TRANSSHIPMENT_ACTS.DATE)
                .as("sales_order_buyer_data");
        val buyers = getBuyers(CONTRACTS.CUSTOMER_ID, salesOrderBuyerData, positionsInfo.field(BUYERS));

        return jooq.create()
                .withRecursive(availableMtrClasses)
                .with(inspectorPermissions)
                .select(TRANSSHIPMENT_ACTS.ID,
                        TRANSSHIPMENT_ACTS.APPROVAL_STATUS,
                        coalesce(currentRequestStatus.field(STATUS), defaultStatusValues.field(STATUS)).as(STATUS),
                        additionalDocumentsTransferStatusField.as(ADDITIONAL_DOCUMENTS_TRANSFER_STATUS),
                        coalesce(transportEventDatesTransferStatus.field(STATUS),
                                inline(TransferStatus.UNAVAILABLE.name())).as(TRANSPORT_EVENT_DATES_TRANSFER_STATUS),
                        SHIPMENT_CONDITIONS.ID,
                        SHIPMENT_CONDITIONS.CODE,
                        SHIPMENT_CONDITIONS.NAME,
                        SHIPMENT_CONDITIONS.TRANSPORTATION_TYPE,
                        TRANSSHIPMENT_ACTS.TANKER_ID,
                        TRANSSHIPMENT_ACTS.NUMBER,
                        TRANSSHIPMENT_ACTS.DATE,
                        TRANSSHIPMENT_ACTS.ARRIVAL_DATE,
                        availableMtrClasses.field(CARGO_TYPE),
                        MATERIAL_TECHNICAL_RESOURCES.ID,
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME,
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
                        additionalVolumes.field(MASS_GOST),
                        additionalVolumes.field(MASS_GROSS),
                        additionalVolumes.field(BARREL_VOLUME),
                        transshipmentPoint.ID,
                        transshipmentPoint.CODE,
                        transshipmentPoint.NAME,
                        transshipmentPoint.ENGLISH_NAME,
                        positionsInfo.field(DEPARTURE_POINTS),
                        destinationPoint.ID,
                        destinationPoint.CODE,
                        destinationPoint.NAME,
                        destinationPoint.ENGLISH_NAME,
                        positionsInfo.field(PRODUCERS),
                        childDocuments.field(VOLUME_VALUE),
                        childDocumentsDataField,
                        previousShoulderDeviation.field(VALUE),
                        field(exists(checkAdditionalDocumentsExist())).as(ADDITIONAL_DOCUMENTS_EXIST),
                        positionsInfo.field(PB_ROUTE_TELEGRAM_NUMBERS),
                        positionsInfo.field(MIN_ROUTE_TELEGRAM_NUMBER),
                        positionsInfo.field(MAX_ROUTE_TELEGRAM_NUMBER),
                        positionsInfo.field(CUSTOMS_CARGO_DECLARATIONS),
                        positionsInfo.field(SHIPMENTS_CONTRACT),
                        positionsInfo.field(SALES_CONTRACTS),
                        positionsInfo.field(PURCHASE_CONTRACTS),
                        field(exists(linkedNextTransshipmentActPositions).or(exists(linkedShortageAllocations)))
                                .as(HAS_LINKED_DOCUMENTS),
                        deletionInfo.field(DELETED),
                        coalesce(tankerName.field(TANKER_NAME_ENGLISH), TRANSSHIPMENT_ACTS.VEHICLE_NUMBER)
                                .as(VEHICLE_NUMBER),
                        loadingOrdersInfo.field(LOADING_ORDERS),
                        loadingOrdersInfo.field(MIN_LOADING_ORDER_DATE),
                        loadingOrdersInfo.field(MAX_LOADING_ORDER_DATE),
                        stampDatesInfo.field(STAMP_DATES),
                        stampDatesInfo.field(MIN_STAMP_DATE),
                        stampDatesInfo.field(MAX_STAMP_DATE),
                        actTankerloads.field(TANKERLOADS_DATA).as(TANKERLOADS_DATA),
                        field(exists(checkExternalLinkedDocumentsExists(TRANSSHIPMENT_ACTS.ID)))
                                .as(HAS_EXTERNAL_LINKED_DOCUMENTS),
                        buyers)
                .from(TRANSSHIPMENT_ACTS)
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(TRANSSHIPMENT_ACTS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .join(transshipmentPoint)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(transshipmentPoint.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(defaultStatusValues).on(
                        (defaultStatusValues.field(STATUS).eq(TransferStatus.UNAVAILABLE.name())
                                .and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS.eq(ApprovalStatus.DRAFT.name())))
                                .or(defaultStatusValues.field(STATUS).eq(TransferStatus.ACTUAL_VERSION_NOT_SENT.name())
                                        .and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS.notEqual(ApprovalStatus.DRAFT.name()))))
                .leftJoin(destinationPoint)
                    .on(TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID.eq(destinationPoint.ID))
                .leftJoin(UOMS)
                    .on(TRANSSHIPMENT_ACTS.UOM_ID.eq(UOMS.ID))
                .leftJoin(CONTRACTS)
                    .on(TRANSSHIPMENT_ACTS.SALES_ORDER_ID.eq(CONTRACTS.ID))
                .leftJoin(CONTRACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACTS.SALES_ORDER_POSITION_ID.eq(CONTRACT_POSITIONS.ID))
                .leftJoin(loadingOrdersInfo)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(loadingOrdersInfo.field(ID)))
                .leftJoin(stampDatesInfo)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(stampDatesInfo.field(ID)))
                .crossApply(deletionInfo)
                .outerApply(additionalVolumes)
                .outerApply(positionsInfo)
                .outerApply(childDocuments)
                .outerApply(previousShoulderDeviation)
                .outerApply(tankerName)
                .outerApply(currentRequestStatus)
                .outerApply(actTankerloads)
                .outerApply(additionalDocumentsRequestStatus)
                .outerApply(transportEventDatesTransferStatus)
                .outerApply(salesOrderBuyerData)
                .where(buildCondition(searchCriteria,
                        inspectorPermissions,
                        availableMtrClasses,
                        defaultStatusValues.field(STATUS),
                        currentRequestStatus.field(STATUS),
                        additionalDocumentsTransferStatusField,
                        deletionInfo.field(DELETED),
                        positionsInfo.field(MARKETS),
                        actVolume,
                        childDocuments.field(VOLUME_VALUE)))
                .fetch(r -> {
                    String uomCode = r.get(UOMS.CODE);
                    BigDecimal volume = Optional.ofNullable(r.get(TRANSSHIPMENT_ACTS.VALUE))
                            .map(v -> v.multiply(getConversionRate(uomCode, TON)))
                            .orElse(BigDecimal.ZERO);
                    BigDecimal shipped = r.get(childDocuments.field(VOLUME_VALUE));

                    boolean deleted = r.get(DELETED);
                    BigDecimal drainDeviation = null;
                    BigDecimal drainDeviationPercent = null;
                    BigDecimal remains = null;

                    if (!deleted) {
                        remains = volume.subtract(Objects.requireNonNullElse(shipped, BigDecimal.ZERO));

                        if (shipped != null) {
                            drainDeviation = remains;
                            drainDeviationPercent = calculateDrainDeviationPercent(drainDeviation, volume);
                        }
                    }

                    Operation operation = r.get(TRANSSHIPMENT_ACTS.OPERATION, operationConverter);

                    TransshipmentActTypeDto actType = buildTransshipmentActType(r, actionTypeConverter);

                    RouteTelegramNumberReportDto routeTelegram = RouteTelegramNumberReportDto.builder()
                            .fullNumber(r.get(PB_ROUTE_TELEGRAM_NUMBERS))
                            .minNumber(r.get(MIN_ROUTE_TELEGRAM_NUMBER))
                            .maxNumber(r.get(MAX_ROUTE_TELEGRAM_NUMBER))
                            .build();

                    LoadingOrdersReportDto loadingOrders = LoadingOrdersReportDto.builder()
                            .loadingOrdersInfo(collectLoadingOrdersInfo(r))
                            .minOrderDate(r.get(loadingOrdersInfo.field(MIN_LOADING_ORDER_DATE)))
                            .maxOrderDate(r.get(loadingOrdersInfo.field(MAX_LOADING_ORDER_DATE)))
                            .build();

                    StampDatesReportDto stampDates = StampDatesReportDto.builder()
                            .stampDatesInfo(r.get(stampDatesInfo.field(STAMP_DATES)))
                            .minStampDate(r.get(stampDatesInfo.field(MIN_STAMP_DATE)))
                            .maxStampDate(r.get(stampDatesInfo.field(MAX_STAMP_DATE)))
                            .build();

                    NominationPositionsReportDto nominationPositions = buildNominationPositions(r);

                    ChildDocumentsReportDto childDocumentsReport = extractChildDocuments(r, childDocumentsDataField);
                    BigDecimal documentValue = r.get(TRANSSHIPMENT_ACTS.DOCUMENT_VALUE);
                    MassComparisonStatus massComparisonStatus = resolveMassComparisonStatus(volume, documentValue);

                    return CargoMovementReportDto.builder()
                            .id(r.get(TRANSSHIPMENT_ACTS.ID))
                            .approvalStatus(r.get(TRANSSHIPMENT_ACTS.APPROVAL_STATUS, approvalStatusConverter))
                            .actType(actType)
                            .transferStatus(r.get(STATUS, transferStatusConverter))
                            .additionalDocumentsTransferStatus(
                                    r.get(ADDITIONAL_DOCUMENTS_TRANSFER_STATUS, transferStatusConverter))
                            .transportEventDatesStatus(
                                    r.get(TRANSPORT_EVENT_DATES_TRANSFER_STATUS, transferStatusConverter))
                            .dataType(searchCriteria.getReportDataType())
                            .shipmentCondition(buildShipmentCondition(r, transportationTypeConverter))
                            .tankerId(r.get(TRANSSHIPMENT_ACTS.TANKER_ID))
                            .number(r.get(TRANSSHIPMENT_ACTS.NUMBER))
                            .date(r.get(TRANSSHIPMENT_ACTS.DATE))
                            .arrivalDate(r.get(TRANSSHIPMENT_ACTS.ARRIVAL_DATE))
                            .cargoType(r.get(availableMtrClasses.field(CARGO_TYPE), cargoTypeConverter))
                            .materialTechnicalResource(buildMaterialTechnicalResource(r))
                            .operation(operation)
                            .volume(volume)
                            .documentValue(documentValue)
                            .salesOrder(buildSalesOrder(r))
                            .salesOrderPositionsId(r.get(CONTRACT_POSITIONS.ID))
                            .vehicleNumber(r.get(VEHICLE_NUMBER))
                            .operationPoint(buildRouteNode(r, transshipmentPoint))
                            .shipmentPoints(buildShipmentPoints(r))
                            .destinationPoint(buildRouteNode(r, destinationPoint))
                            .manufacturers(buildManufacturers(r))
                            .additionalDocumentsExist(r.get(ADDITIONAL_DOCUMENTS_EXIST))
                            .routeTelegramNumbers(routeTelegram)
                            .customsCargoDeclaration(r.get(positionsInfo.field(CUSTOMS_CARGO_DECLARATIONS)))
                            .hasLinkedDocuments(r.get(HAS_LINKED_DOCUMENTS))
                            .deleted(deleted)
                            .childDocumentsReport(childDocumentsReport)
                            .gostVolume(r.get(additionalVolumes.field(MASS_GOST)))
                            .grossVolume(r.get(additionalVolumes.field(MASS_GROSS)))
                            .barrelVolume(r.get(additionalVolumes.field(BARREL_VOLUME)))
                            .remains(remains)
                            .drainDeviation(drainDeviation)
                            .drainDeviationPercent(drainDeviationPercent)
                            .previousShoulderDeviation(r.get(previousShoulderDeviation.field(VALUE)))
                            .loadingOrders(loadingOrders)
                            .stampDates(stampDates)
                            .nominationPositions(nominationPositions)
                            .contractNumber(r.get(positionsInfo.field(SHIPMENTS_CONTRACT)))
                            .salesContractNumbers(r.get(positionsInfo.field(SALES_CONTRACTS)))
                            .purchaseContractNumbers(r.get(positionsInfo.field(PURCHASE_CONTRACTS)))
                            .hasExternalLinkedDocuments(r.get(HAS_EXTERNAL_LINKED_DOCUMENTS))
                            .massComparisonStatus(massComparisonStatus)
                            .buyers(buildBuyers(r))
                            .build();
                });
    }

    private Select<? extends Record> checkAdditionalDocumentsExist() {
        return selectOne()
                .from(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS)
                .where(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID));
    }

    private Select<? extends Record> buildAdditionalVolume() {
        return select((max(when(UOMS.CODE.eq(TON), TRANSSHIPMENT_ACT_AMOUNTS.VALUE))).as(MASS_GOST),
                (max(when(UOMS.CODE.eq(TON_GROSS), TRANSSHIPMENT_ACT_AMOUNTS.VALUE))).as(MASS_GROSS),
                (max(when(UOMS.CODE.eq(BARREL), TRANSSHIPMENT_ACT_AMOUNTS.VALUE))).as(BARREL_VOLUME))
                .from(TRANSSHIPMENT_ACT_AMOUNTS)
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACT_AMOUNTS.UOM_ID.eq(UOMS.ID))
                .where(TRANSSHIPMENT_ACT_AMOUNTS.TRANSSHIPMENT_ACT_ID.eq(TRANSSHIPMENT_ACTS.ID));
    }

    private TransshipmentActTypeDto buildTransshipmentActType(Record record, ActionTypeConverter converter) {
        return TransshipmentActTypeDto.builder()
                .id(record.get(TRANSSHIPMENT_ACT_TYPES.ID))
                .name(record.get(TRANSSHIPMENT_ACT_TYPES.NAME))
                .actionType(record.get(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE, converter))
                .build();
    }

    private ShipmentConditionDto buildShipmentCondition(Record record,
                                                        TransportationTypeConverter converter) {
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
                    .englishName(record.get(routeNodes.ENGLISH_NAME))
                    .build();
        }
        return null;
    }

    private MaterialTechnicalResourceDto buildMaterialTechnicalResource(Record record) {
        return MaterialTechnicalResourceDto.builder()
                .id(record.get(MATERIAL_TECHNICAL_RESOURCES.ID))
                .name(record.get(MATERIAL_TECHNICAL_RESOURCES.NAME))
                .englishName(record.get(MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME))
                .build();
    }
}
