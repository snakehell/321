package com.icicall.lukoil.superproject.db.cargomovement;

import com.icicall.lukoil.superproject.application.cargomovement.CargoMovementCustomizablePrintedFormQuery;
import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.DocumentInfoImpl;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementExcelExportType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.MassComparisonStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.printedform.CargoMovementPrintedForm;
import com.icicall.lukoil.superproject.common.web.cargomovement.printedform.CargoMovementPrintedFormPosition;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDataDto;
import com.icicall.lukoil.superproject.common.web.planbatches.SubsoilTractVolumeWithLicenceInfo;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.ApprovalStatusConverter;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import com.icicall.lukoil.superproject.db.converters.SalesMarketConverter;
import com.icicall.lukoil.superproject.db.converters.TransferStatusConverter;
import com.icicall.lukoil.superproject.db.tables.Counterparties;
import com.icicall.lukoil.superproject.db.tables.RouteNodes;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActs;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Field;
import org.jooq.JSON;
import org.jooq.JSONB;
import org.jooq.Record;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Routines.getCounterpartyData;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORIES;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SALES_PLACES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.cargomovement.ChildDocumentsUtils.extractChildDocuments;
import static com.icicall.lukoil.superproject.db.cargomovement.LoadingOrdersInfoView.LOADING_ORDERS;
import static com.icicall.lukoil.superproject.db.cargomovement.LoadingOrdersInfoView.buildLoadingOrdersInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.LoadingOrdersInfoView.collectLoadingOrdersInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.ShipmentsInfoView.RECEIPT_VALUE;
import static com.icicall.lukoil.superproject.db.cargomovement.ShipmentsInfoView.buildCondition;
import static com.icicall.lukoil.superproject.db.cargomovement.ShipmentsInfoView.buildReceiptInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.StampDatesInfoView.STAMP_DATES;
import static com.icicall.lukoil.superproject.db.cargomovement.StampDatesInfoView.buildStampDatesInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.ACT_INTEGRATION_STATUS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.BUYERS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.CUSTOMS_CARGO_DECLARATIONS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.DEPARTURE_POINTS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.LINKED_PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.MARKETS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.POSITION_INTEGRATION_MESSAGE;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.POSITION_INTEGRATION_STATUS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.PRODUCERS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.PURCHASE_CONTRACTS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.ROUTE_TELEGRAMS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.SALES_CONTRACTS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.SHIPMENTS_CONTRACT;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.TANKERLOADS_DATA;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.TANKERLOAD_ID;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.TANKERLOAD_LOADING_ORDER_POSITION;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.TANKERLOAD_SHIPPING_DATE_SINCE;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.TANKERLOAD_SHIPPING_DATE_TILL;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.VOLUME_VALUE;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildActTankerloads;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildBuyers;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildChildDocuments;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildDeletionInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildIntegrationRequestStatuses;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildManufacturers;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildNominationPositions;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildPositionsInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildPreviousShoulderDeviation;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildPreviousShoulderDeviationForPosition;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildShipmentPoints;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildTankerloadData;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.calculateDrainDeviationPercent;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.getBuyers;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.resolveMassComparisonStatus;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.ADDITIONAL_DOCUMENTS_TRANSFER_STATUS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.buildAdditionalDocumentsRequestStatus;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.buildDefaultTransferStatusValues;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.getAdditionalDocumentsTransferStatusField;
import static com.icicall.lukoil.superproject.db.contracts.ContractsUtils.getContractNumberField;
import static com.icicall.lukoil.superproject.db.recalculationparams.RecalculationParamsView.buildVolumeWeightRecalcParams;
import static com.icicall.lukoil.superproject.db.subsoiltracts.SubsoilTractsView.buildSubsoilTractVolumeWithLicence;
import static com.icicall.lukoil.superproject.db.subsoiltracts.SubsoilTractsView.buildSubsoilTractVolumeWithLicenceForActs;
import static com.icicall.lukoil.superproject.db.transshipmentacts.TransshipmentActPositionsAdditionalVolumeView.buildTransshipmentActAdditionalVolumes;
import static com.icicall.lukoil.superproject.db.transshipmentacts.TransshipmentActPositionsAdditionalVolumeView.buildTransshipmentActPositionsAdditionalVolumes;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationUtils.POSITION_REMAINS;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationUtils.buildRemainsInfo;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationUtils.buildShippedVolume;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.buildNameHolder;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.CONTRACT_REGISTRY_NUMBER;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.buildInspectorPermissionCte;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.INTEGRATION_VERSION;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static com.icicall.lukoil.superproject.db.views.JooqFields.BARREL_VOLUME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CHLORINE_SALTS_MASS_CONCENTRATION;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CHLORINE_SALTS_MASS_PERCENTAGE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DELETED;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GOST;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.OIL_DENSITY_AT_15_DEGREES;
import static com.icicall.lukoil.superproject.db.views.JooqFields.OIL_DENSITY_AT_20_DEGREES;
import static com.icicall.lukoil.superproject.db.views.JooqFields.SEDIMENTS_MASS_PERCENTAGE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.SULFUR_MASS_PERCENTAGE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.WATER_MASS_PERCENTAGE;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoMovementCustomizablePrintedFormQueryImpl implements CargoMovementCustomizablePrintedFormQuery {
    private static final RouteNodes SHIPMENT_STATIONS = ROUTE_NODES.as("SHIPMENT_STATIONS");
    private static final RouteNodes ARRIVAL_POINTS = ROUTE_NODES.as("ARRIVAL_POINTS");
    private static final RouteNodes BORDER_CROSSING_POINTS = ROUTE_NODES.as("BORDER_CROSSING_POINTS");
    private static final RouteNodes FORWARDING_TERMINATION_POINTS = ROUTE_NODES.as("FORWARDING_TERMINATION_POINTS");
    private static final RouteNodes OPERATION_STATIONS = ROUTE_NODES.as("OPERATION_STATIONS");
    private static final RouteNodes DESTINATION_STATIONS = ROUTE_NODES.as("DESTINATION_STATIONS");
    private static final RouteNodes BORDER_CROSSING_STATIONS = ROUTE_NODES.as("BORDER_CROSSING_STATIONS");
    private static final TransshipmentActs PREVIOUS_ACTS = TRANSSHIPMENT_ACTS.as("PREVIOUS_ACTS");
    private static final Counterparties CONSIGNEES = COUNTERPARTIES.as("CONSIGNEES");
    private static final Counterparties RESOURCE_OWNERS = COUNTERPARTIES.as("RESOURCE_OWNERS");
    private static final Counterparties SHIPPERS = COUNTERPARTIES.as("SHIPPERS");
    private static final Counterparties PAYERS = COUNTERPARTIES.as("PAYERS");
    private static final Counterparties FORWARDERS = COUNTERPARTIES.as("FORWARDERS");

    private static final Field<String> TRANSPORT_EVENT_DATES_TRANSFER_STATUS
            = field("transport_event_dates_transfer_status", String.class);
    private static final Field<String> SALES_CONTRACT_NUMBER = field("sales_contract_numbers", String.class);
    private static final Field<String> PURCHASE_CONTRACT_NUMBER = field("purchase_contract_numbers", String.class);
    private static final Field<String> VEHICLE_ON_SHIPMENT = field("vehicle_on_shipment", String.class);
    private static final Field<Boolean> ROUTE_CHANGE_INDICATOR = field("route_change_indicator", Boolean.class);

    Jooq jooq;

    @Override
    public CargoMovementPrintedForm perform(@NonNull CargoMovementSearchCriteria searchCriteria,
                                            @NonNull CargoMovementExcelExportType exportType) {

        List<CargoMovementPrintedFormPosition> positions = exportType == CargoMovementExcelExportType.DOCUMENTS
                ? getDataForDocuments(searchCriteria)
                : getDataForPositions(searchCriteria);

        return CargoMovementPrintedForm.builder()
                .sinceDate(searchCriteria.getSinceDate())
                .tillDate(searchCriteria.getTillDate())
                .reportDataType(searchCriteria.getReportDataType())
                .positions(positions)
                .build();
    }

    private List<CargoMovementPrintedFormPosition> getDataForDocuments(
            @NonNull CargoMovementSearchCriteria searchCriteria) {

        return searchCriteria.getReportDataType() == ReportDataType.SHIPMENT
                ? getShipmentsForDocumentRegister(searchCriteria)
                : getTransshipmentActsForDocumentRegister(searchCriteria);
    }

    private List<CargoMovementPrintedFormPosition> getDataForPositions(
            @NonNull CargoMovementSearchCriteria searchCriteria) {

        val salesContracts = CONTRACTS.as("sales_contracts");
        val purchaseContracts = CONTRACTS.as("purchase_contracts");
        val inventoryPositionSalesContracts = CONTRACTS.as("inventory_position_sales_contracts");
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val inspectorPermissions
                = buildInspectorPermissionCte(searchCriteria.getUserCompanyId(), searchCriteria.getCargoType());

        val currentRequestStatus = buildIntegrationRequestStatuses(TRANSSHIPMENT_ACTS.ID,
                TRANSSHIPMENT_ACT_POSITIONS.ID);
        val defaultStatusValues = buildDefaultTransferStatusValues();
        val versionStatus = when(
                currentRequestStatus.field(INTEGRATION_VERSION).eq(TRANSSHIPMENT_ACTS.APPROVAL_STATUS_TIMESTAMP),
                currentRequestStatus.field(POSITION_INTEGRATION_STATUS));
        val additionalDocumentsRequestStatus = buildAdditionalDocumentsRequestStatus(TRANSSHIPMENT_ACTS.ID,
                TRANSSHIPMENT_ACTS.ADDITIONAL_DOCUMENTS_VERSION);
        val additionalDocumentsTransferStatusField
                = getAdditionalDocumentsTransferStatusField(additionalDocumentsRequestStatus);
        val transportEventDatesTransferStatus = buildCurrentRequestStatus(TRANSSHIPMENT_ACTS.ID.cast(String.class),
                inline(null, LocalDateTime.class),
                TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES,
                DataFlow.ACT_TRANSPORT_EVENT_DATES);
        val previousShoulderDeviation = buildPreviousShoulderDeviationForPosition(TRANSSHIPMENT_ACT_POSITIONS.ID);

        val positionDeparturePointId = coalesce(PREVIOUS_ACTS.TRANSSHIPMENT_POINT_ID,
                SHIPMENTS.DEPARTURE_STATION_ID,
                PLAN_BATCHES.DEPARTURE_POINT_ID,
                INVENTORIES.TRANSSHIPMENT_POINT_ID);

        val additionalVolumes = buildTransshipmentActPositionsAdditionalVolumes(TRANSSHIPMENT_ACT_POSITIONS.ID);
        val loadingOrdersInfo = buildLoadingOrdersInfo();
        val stampDatesInfo = buildStampDatesInfo();
        val deletionInfo = buildDeletionInfo(TRANSSHIPMENT_ACTS.ID);

        val childDocuments = buildChildDocuments(TRANSSHIPMENT_ACTS.ID);

        val subsoilTractsVolumesWithLicenceField = field("subsoil_tract_volume_with_licence_info", JSON.class);

        val subsoilTractsVolumesWithLicence = buildSubsoilTractVolumeWithLicence(PLAN_BATCHES.ID,
                subsoilTractsVolumesWithLicenceField);

        val tankerName = TankerNamesView.getTankerNameByDate(TRANSSHIPMENT_ACTS.TANKER_ID, TRANSSHIPMENT_ACTS.DATE);
        val shipmentTankerName = TankerNamesView.getTankerNameByDate(SHIPMENTS.TANKER_ID, SHIPMENTS.SHIPMENT_DATE);
        val actVolume = when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACTS.VALUE.multiply(getConversionRate(KG, TON)))
                .otherwise(TRANSSHIPMENT_ACTS.VALUE);

        val shipped = buildShippedVolume(TRANSSHIPMENT_ACTS.ID,
                SHIPMENTS.ID,
                INVENTORY_POSITIONS.ID);
        val remainsInfo = buildRemainsInfo(TRANSSHIPMENT_ACT_POSITIONS.ID,
                TRANSSHIPMENT_ACTS.ID,
                shipped.field(VALUE),
                SHIPMENTS.ID,
                INVENTORY_POSITIONS.ID);

        val cargoTypeConverter = new CargoTypeConverter();
        val transferStatusConverter = new TransferStatusConverter();
        val approvalStatusConverter = new ApprovalStatusConverter();
        val recalculationParams = buildVolumeWeightRecalcParams();
        val shipmentOrderContracts = CONTRACTS.as("shipment_order_contracts");
        val buyerId = coalesce(CONTRACTS.CUSTOMER_ID,
                shipmentOrderContracts.CUSTOMER_ID,
                SHIPMENTS.PAYER_ID,
                inventoryPositionSalesContracts.CUSTOMER_ID,
                PLAN_BATCHES.CUSTOMER_ID);
        val buyers = getCounterpartyData(buyerId, TRANSSHIPMENT_ACTS.DATE).as("buyers");

        var query = jooq.create()
                .withRecursive(availableMtrClasses)
                .with(inspectorPermissions)
                .select(TRANSSHIPMENT_ACTS.ID,
                        availableMtrClasses.field(CARGO_TYPE),
                        versionStatus.as(POSITION_INTEGRATION_STATUS),
                        currentRequestStatus.field(POSITION_INTEGRATION_MESSAGE),
                        additionalDocumentsRequestStatus.field(STATUS).as(ADDITIONAL_DOCUMENTS_TRANSFER_STATUS),
                        transportEventDatesTransferStatus.field(STATUS).as(TRANSPORT_EVENT_DATES_TRANSFER_STATUS),
                        SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_DATE,
                        TRANSSHIPMENT_ACTS.APPROVAL_STATUS,
                        TRANSSHIPMENT_ACT_TYPES.NAME,
                        TRANSSHIPMENT_ACTS.NUMBER,
                        TRANSSHIPMENT_ACTS.DATE,
                        TRANSSHIPMENT_ACTS.VEHICLE_NUMBER,
                        TRANSSHIPMENT_ACTS.DOCUMENT_VALUE,
                        TRANSSHIPMENT_ACTS.DELIVERY_DATE,
                        SHIPMENT_CONDITIONS.NAME,
                        tankerName.field(TANKER_NAME_ENGLISH),
                        TANKERLOADS.ID.as(TANKERLOAD_ID),
                        TANKERLOADS.SHIPPING_DATE_SINCE.as(TANKERLOAD_SHIPPING_DATE_SINCE),
                        TANKERLOADS.SHIPPING_DATE_TILL.as(TANKERLOAD_SHIPPING_DATE_TILL),
                        TANKERLOADS.LOADING_ORDER_POSITION.as(TANKERLOAD_LOADING_ORDER_POSITION),
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME,
                        TRANSSHIPMENT_ACT_POSITIONS.ID,
                        TRANSSHIPMENT_ACT_POSITIONS.DELETED,
                        TRANSSHIPMENT_ACT_POSITIONS.CUSTOMS_CARGO_DECLARATION,
                        ROUTE_NODES.NAME,
                        ROUTE_NODES.ENGLISH_NAME,
                        OPERATION_STATIONS.NAME,
                        OPERATION_STATIONS.ENGLISH_NAME,
                        DESTINATION_STATIONS.NAME,
                        DESTINATION_STATIONS.ENGLISH_NAME,
                        PREVIOUS_ACTS.NUMBER,
                        PREVIOUS_ACTS.DATE,
                        PREVIOUS_ACTS.VEHICLE_NUMBER,
                        TRANSSHIPMENT_ACT_POSITIONS.VALUE,
                        UOMS.CODE,
                        additionalVolumes.field(MASS_GROSS),
                        additionalVolumes.field(MASS_GOST),
                        additionalVolumes.field(BARREL_VOLUME),
                        SHIPMENTS.WAYBILL_NUMBER,
                        coalesce(shipmentTankerName.field(TANKER_NAME_ENGLISH), SHIPMENTS.VEHICLE_NUMBER)
                                .as(VEHICLE_ON_SHIPMENT),
                        SHIPMENTS.SHIPMENT_DATE,
                        PLAN_BATCHES.ID,
                        PLAN_BATCHES.SHIPPING_PERIOD,
                        subsoilTractsVolumesWithLicence.field(subsoilTractsVolumesWithLicenceField),
                        SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                        salesContracts.QUANTITY_CONVERSION_TABLE,
                        recalculationParams.field(OIL_DENSITY_AT_15_DEGREES),
                        recalculationParams.field(OIL_DENSITY_AT_20_DEGREES),
                        recalculationParams.field(WATER_MASS_PERCENTAGE),
                        recalculationParams.field(SEDIMENTS_MASS_PERCENTAGE),
                        recalculationParams.field(SULFUR_MASS_PERCENTAGE),
                        recalculationParams.field(CHLORINE_SALTS_MASS_PERCENTAGE),
                        recalculationParams.field(CHLORINE_SALTS_MASS_CONCENTRATION),
                        when(availableMtrClasses.field(CARGO_TYPE).eq(CargoType.OIL_PRODUCT.name()),
                                SHIPMENTS.CONTRACT_NUMBER)
                                .otherwise(getContractNumberField(salesContracts)).as(SALES_CONTRACT_NUMBER),
                        getContractNumberField(purchaseContracts).as(PURCHASE_CONTRACT_NUMBER),
                        TRANSSHIPMENT_ACTS.ARRIVAL_DATE,
                        TRANSSHIPMENT_ACT_POSITIONS.CONTAINER_NUMBER,
                        OIL_TYPES.NAME,
                        OIL_TYPES.ENGLISH_NAME,
                        previousShoulderDeviation.field(VALUE),
                        BORDER_CROSSING_POINTS.NAME,
                        BORDER_CROSSING_POINTS.ENGLISH_NAME,
                        TRANSSHIPMENT_ACTS.FORWARDING_TERMINATION_DATE,
                        ARRIVAL_POINTS.NAME,
                        ARRIVAL_POINTS.ENGLISH_NAME,
                        TRANSSHIPMENT_ACTS.BORDER_CROSSING_DATE,
                        FORWARDING_TERMINATION_POINTS.NAME,
                        FORWARDING_TERMINATION_POINTS.ENGLISH_NAME,
                        loadingOrdersInfo.field(LOADING_ORDERS),
                        stampDatesInfo.field(STAMP_DATES),
                        getContractNumberField(CONTRACTS).as(CONTRACT_REGISTRY_NUMBER),
                        SALES_PLACES.NAME,
                        SALES_PLACES.ENGLISH_NAME,
                        CONSIGNEES.NAME,
                        CONSIGNEES.ENGLISH_NAME,
                        COUNTERPARTIES.NAME,
                        COUNTERPARTIES.ENGLISH_NAME,
                        SHIPMENTS.SHIPMENT_REQUEST,
                        coalesce(TRANSSHIPMENT_ACT_POSITIONS.ROUTE_CHANGE_INDICATOR, false).as(ROUTE_CHANGE_INDICATOR),
                        TRANSSHIPMENT_ACT_POSITIONS.PRIMARY_POSITION,
                        INVENTORIES.NUMBER,
                        INVENTORIES.DATE,
                        INVENTORY_POSITIONS.NUMBER,
                        remainsInfo.field(POSITION_REMAINS),
                        shipped.field(VALUE),
                        buyers.NAME,
                        buyers.ENGLISH_NAME)
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACT_TYPES.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(TRANSSHIPMENT_ACTS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(UOMS)
                    .on(UOMS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID))
                .join(OPERATION_STATIONS)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(OPERATION_STATIONS.ID))
                .outerApply(currentRequestStatus)
                .leftJoin(defaultStatusValues)
                    .on((TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                            .or(currentRequestStatus.field(POSITION_INTEGRATION_STATUS).isNotNull()))
                            .and((defaultStatusValues.field(STATUS).eq(TransferStatus.ACTUAL_VERSION_NOT_SENT.name())
                                    .and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS.eq(ApprovalStatus.APPROVED.name()))
                                    .and(currentRequestStatus.field(INTEGRATION_VERSION)
                                            .lt(TRANSSHIPMENT_ACTS.APPROVAL_STATUS_TIMESTAMP)))
                                    .or(defaultStatusValues.field(STATUS).eq(TransferStatus.UNAVAILABLE.name()))))
                .leftJoin(SHIPMENTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .leftJoin(PLAN_BATCHES)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .leftJoin(SHIPPING_DOCUMENTS)
                    .on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(SHIPPING_DOCUMENTS.ID))
                .leftJoin(DESTINATION_STATIONS)
                    .on(DESTINATION_STATIONS.ID.eq(TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID))
                .leftJoin(CONSIGNEES)
                    .on(PLAN_BATCHES.CONSIGNEE_ID.eq(CONSIGNEES.ID))
                .leftJoin(PREVIOUS_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(PREVIOUS_ACTS.ID))
                .leftJoin(salesContracts)
                    .on(salesContracts.ID.eq(PLAN_BATCHES.SALES_CONTRACT_ID))
                .leftJoin(purchaseContracts)
                    .on(purchaseContracts.ID.eq(PLAN_BATCHES.PURCHASE_CONTRACT_ID))
                .leftJoin(CONTRACTS)
                    .on(TRANSSHIPMENT_ACTS.SALES_ORDER_ID.eq(CONTRACTS.ID))
                .leftJoin(TANKERLOAD_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID.eq(TANKERLOAD_POSITIONS.ID)
                            .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED))
                .leftJoin(TANKERLOADS)
                    .on(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID))
                .leftJoin(recalculationParams)
                    .on(recalculationParams.field(ID).eq(TRANSSHIPMENT_ACTS.ID))
                .leftJoin(OIL_TYPES)
                    .on(OIL_TYPES.ID.eq(PLAN_BATCHES.OIL_TYPE_ID))
                .leftJoin(ARRIVAL_POINTS)
                    .on(TRANSSHIPMENT_ACTS.ARRIVAL_POINT_ID.eq(ARRIVAL_POINTS.ID))
                .leftJoin(BORDER_CROSSING_POINTS)
                    .on(TRANSSHIPMENT_ACTS.BORDER_CROSSING_POINT_ID.eq(BORDER_CROSSING_POINTS.ID))
                .leftJoin(FORWARDING_TERMINATION_POINTS)
                    .on(TRANSSHIPMENT_ACTS.FORWARDING_TERMINATION_POINT_ID.eq(FORWARDING_TERMINATION_POINTS.ID))
                .leftJoin(loadingOrdersInfo)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(loadingOrdersInfo.field(ID)))
                .leftJoin(stampDatesInfo)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(stampDatesInfo.field(ID)))
                .leftJoin(SALES_PLACES)
                    .on(SALES_PLACES.ID.eq(PLAN_BATCHES.SALES_PLACE_ID))
                .leftJoin(INVENTORY_POSITIONS)
                    .on(INVENTORY_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID))
                .leftJoin(INVENTORIES)
                    .on(INVENTORIES.ID.eq(INVENTORY_POSITIONS.INVENTORY_ID))
                .leftJoin(ROUTE_NODES)
                    .on(positionDeparturePointId.eq(ROUTE_NODES.ID))
                .leftJoin(COUNTERPARTIES)
                    .on(coalesce(SHIPMENTS.REFINERY_ID, PLAN_BATCHES.PRODUCER_ID, INVENTORY_POSITIONS.REFINERY_ID)
                            .eq(COUNTERPARTIES.ID))
                .leftJoin(inventoryPositionSalesContracts)
                    .on(INVENTORY_POSITIONS.SALES_CONTRACT_ID.eq(inventoryPositionSalesContracts.ID))
                .leftJoin(shipmentOrderContracts)
                    .on(SHIPMENTS.ORDER_NUMBER_LUKOIL.eq(shipmentOrderContracts.CODE))
                .crossApply(deletionInfo)
                .outerApply(additionalVolumes)
                .outerApply(tankerName)
                .outerApply(shipmentTankerName)
                .outerApply(additionalDocumentsRequestStatus)
                .outerApply(childDocuments)
                .outerApply(subsoilTractsVolumesWithLicence)
                .outerApply(transportEventDatesTransferStatus)
                .outerApply(previousShoulderDeviation)
                .outerApply(shipped)
                .outerApply(remainsInfo)
                .outerApply(buyers)
                .where(TransshipmentActQueriesUtils.buildCondition(searchCriteria,
                        inspectorPermissions,
                        availableMtrClasses,
                        defaultStatusValues.field(STATUS),
                        currentRequestStatus.field(ACT_INTEGRATION_STATUS),
                        additionalDocumentsTransferStatusField,
                        deletionInfo.field(DELETED),
                        SHIPMENTS.SALES_MARKET,
                        actVolume,
                        childDocuments.field(VOLUME_VALUE)));

        return query.fetch(r -> {
            String uomCode = r.get(UOMS.CODE);
            BigDecimal volume = Optional.ofNullable(r.get(TRANSSHIPMENT_ACTS.VALUE))
                    .map(v -> v.multiply(getConversionRate(uomCode, TON)))
                    .orElse(BigDecimal.ZERO);
            BigDecimal documentValue = r.get(TRANSSHIPMENT_ACTS.DOCUMENT_VALUE);
            MassComparisonStatus massComparisonStatus = resolveMassComparisonStatus(volume, documentValue);

            SubsoilTractVolumeWithLicenceInfo[] subsoilTractsInfo = r.get(
                    subsoilTractsVolumesWithLicence.field(subsoilTractsVolumesWithLicenceField),
                    SubsoilTractVolumeWithLicenceInfo[].class);

            LocalDate inventoryDate = r.get(INVENTORIES.DATE);
            InventoryPositionDataDto surplus = inventoryDate == null
                    ? null
                    : InventoryPositionDataDto.builder()
                            .inventoryDate(inventoryDate)
                            .inventoryNumber(r.get(INVENTORIES.NUMBER))
                            .positionNumber(r.get(INVENTORY_POSITIONS.NUMBER))
                            .build();

            BigDecimal drainDeviation = null;
            BigDecimal drainDeviationPercent = null;
            BigDecimal remains = r.get(POSITION_REMAINS);

            if (r.get(shipped.field(VALUE)) != null) {
                drainDeviation = remains;
                drainDeviationPercent = calculateDrainDeviationPercent(drainDeviation, volume);
            }

            val shipmentPoints = Optional.ofNullable(r.get(ROUTE_NODES.NAME))
                    .map(name -> RouteNodeDto.builder()
                            .name(name)
                            .englishName(r.get(ROUTE_NODES.ENGLISH_NAME))
                            .build())
                    .map(List::of)
                    .orElseGet(Collections::emptyList);

            val producer = Optional.ofNullable(r.get(COUNTERPARTIES.NAME))
                    .map(name -> CounterpartyDto.builder()
                            .name(name)
                            .englishName(r.get(COUNTERPARTIES.ENGLISH_NAME))
                            .build())
                    .map(List::of)
                    .orElseGet(Collections::emptyList);

            return CargoMovementPrintedFormPosition.builder()
                    .cargoMovementId(r.get(TRANSSHIPMENT_ACTS.ID))
                    .cargoType(r.get(availableMtrClasses.field(CARGO_TYPE), cargoTypeConverter))
                    .transferStatus(r.get(POSITION_INTEGRATION_STATUS, transferStatusConverter))
                    .transportEventDatesStatus(r.get(TRANSPORT_EVENT_DATES_TRANSFER_STATUS, transferStatusConverter))
                    .additionalDocumentsTransferStatus(
                            r.get(ADDITIONAL_DOCUMENTS_TRANSFER_STATUS, transferStatusConverter))
                    .massComparisonStatus(massComparisonStatus)
                    .lastResponseMessageFromLukoil(r.get(currentRequestStatus.field(POSITION_INTEGRATION_MESSAGE)))
                    .status(r.get(TRANSSHIPMENT_ACTS.APPROVAL_STATUS, approvalStatusConverter))
                    .documentType(r.get(TRANSSHIPMENT_ACT_TYPES.NAME))
                    .documentNumber(r.get(TRANSSHIPMENT_ACTS.NUMBER))
                    .documentDate(DateUtils.convertToDate(r.get(TRANSSHIPMENT_ACTS.DATE)))
                    .shipmentCondition(r.get(SHIPMENT_CONDITIONS.NAME))
                    .vehicleNumber(r.get(TRANSSHIPMENT_ACTS.VEHICLE_NUMBER))
                    .tankerName(r.get(tankerName.field(TANKER_NAME_ENGLISH)))
                    .tankerloadData(buildTankerloadData(r))
                    .ccdNumber(r.get(TRANSSHIPMENT_ACT_POSITIONS.CUSTOMS_CARGO_DECLARATION))
                    .shipmentPoints(shipmentPoints)
                    .operationPoint(buildNameHolder(r, OPERATION_STATIONS.NAME, OPERATION_STATIONS.ENGLISH_NAME))
                    .destinationPoint(buildNameHolder(r, DESTINATION_STATIONS.NAME, DESTINATION_STATIONS.ENGLISH_NAME))
                    .product(buildNameHolder(r,
                            MATERIAL_TECHNICAL_RESOURCES.NAME,
                            MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME))
                    .deleted(r.get(TRANSSHIPMENT_ACT_POSITIONS.DELETED))
                    .previousActNumber(r.get(PREVIOUS_ACTS.NUMBER))
                    .previousActDate(DateUtils.convertToDate(r.get(PREVIOUS_ACTS.DATE)))
                    .previousActVehicleNumber(r.get(PREVIOUS_ACTS.VEHICLE_NUMBER))
                    .netMassInTons(r.get(TRANSSHIPMENT_ACT_POSITIONS.VALUE))
                    .uomCode(uomCode)
                    .grossMassInTons(r.get(additionalVolumes.field(MASS_GROSS)))
                    .netMassInTonsByGost(r.get(additionalVolumes.field(MASS_GOST)))
                    .grossVolumeInBarrels(r.get(additionalVolumes.field(BARREL_VOLUME)))
                    .shipmentDocumentNumber(r.get(SHIPMENTS.WAYBILL_NUMBER))
                    .vehicleOnShipment(r.get(VEHICLE_ON_SHIPMENT))
                    .shipmentDate(DateUtils.convertToDate(r.get(SHIPMENTS.SHIPMENT_DATE)))
                    .planBatchNumber(r.get(PLAN_BATCHES.ID))
                    .planBatchDate(r.get(PLAN_BATCHES.SHIPPING_PERIOD))
                    .routeTelegramNumber(r.get(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER))
                    .conversionTableNumber(r.get(salesContracts.QUANTITY_CONVERSION_TABLE))
                    .oilDensityAt15Degrees(r.get(recalculationParams.field(OIL_DENSITY_AT_15_DEGREES)))
                    .oilDensityAt20Degrees(r.get(recalculationParams.field(OIL_DENSITY_AT_20_DEGREES)))
                    .waterMassPercentage(r.get(recalculationParams.field(WATER_MASS_PERCENTAGE)))
                    .sedimentsMassPercentage(r.get(recalculationParams.field(SEDIMENTS_MASS_PERCENTAGE)))
                    .sulfurSaltsMassPercentage(r.get(recalculationParams.field(SULFUR_MASS_PERCENTAGE)))
                    .chlorineSaltsMassPercentage(r.get(recalculationParams.field(CHLORINE_SALTS_MASS_PERCENTAGE)))
                    .chlorineSaltsMassConcentration(r.get(recalculationParams.field(CHLORINE_SALTS_MASS_CONCENTRATION)))
                    .salesContractNumber(r.get(SALES_CONTRACT_NUMBER))
                    .purchaseContractNumber(r.get(PURCHASE_CONTRACT_NUMBER))
                    .subsoilTracts(List.of(subsoilTractsInfo))
                    .routeTelegramDate(DateUtils.convertToDate(r.get(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_DATE)))
                    .positionId(r.get(TRANSSHIPMENT_ACT_POSITIONS.ID))
                    .deliveryDate(DateUtils.convertToDate(r.get(TRANSSHIPMENT_ACTS.DELIVERY_DATE)))
                    .containerNumber(r.get(TRANSSHIPMENT_ACT_POSITIONS.CONTAINER_NUMBER))
                    .oilType(buildNameHolder(r, OIL_TYPES.NAME, OIL_TYPES.ENGLISH_NAME))
                    .previousShoulderDeviation(r.get(previousShoulderDeviation.field(VALUE)))
                    .arrivalDate(DateUtils.convertToDate(r.get(TRANSSHIPMENT_ACTS.ARRIVAL_DATE)))
                    .arrivalPoint(buildNameHolder(r, ARRIVAL_POINTS.NAME, ARRIVAL_POINTS.ENGLISH_NAME))
                    .borderCrossingDate(DateUtils.convertToDate(r.get(TRANSSHIPMENT_ACTS.BORDER_CROSSING_DATE)))
                    .borderCrossingPoint(buildNameHolder(r,
                            BORDER_CROSSING_POINTS.NAME,
                            BORDER_CROSSING_POINTS.ENGLISH_NAME))
                    .forwardingTerminationDate(
                            DateUtils.convertToDate(r.get(TRANSSHIPMENT_ACTS.FORWARDING_TERMINATION_DATE)))
                    .forwardingTerminationPoint(buildNameHolder(r,
                            FORWARDING_TERMINATION_POINTS.NAME,
                            FORWARDING_TERMINATION_POINTS.ENGLISH_NAME))
                    .loadingOrdersInfo(collectLoadingOrdersInfo(r))
                    .stampDatesInfo(r.get(stampDatesInfo.field(STAMP_DATES)))
                    .salesOrder(r.get(CONTRACT_REGISTRY_NUMBER))
                    .salesPlace(buildNameHolder(r, SALES_PLACES.NAME, SALES_PLACES.ENGLISH_NAME))
                    .consignee(buildNameHolder(r, CONSIGNEES.NAME, CONSIGNEES.ENGLISH_NAME))
                    .producers(producer)
                    .shipmentRequest(r.get(SHIPMENTS.SHIPMENT_REQUEST))
                    .routeChangeIndicator(r.get(ROUTE_CHANGE_INDICATOR))
                    .primaryPosition(r.get(TRANSSHIPMENT_ACT_POSITIONS.PRIMARY_POSITION))
                    .surplus(surplus)
                    .remains(remains)
                    .drainDeviation(drainDeviation)
                    .drainDeviationPercent(drainDeviationPercent)
                    .buyers(buildBuyers(r, buyers))
                    .build();
        });
    }

    private List<CargoMovementPrintedFormPosition> getShipmentsForDocumentRegister(
            @NonNull CargoMovementSearchCriteria searchCriteria) {

        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val inspectorPermissions
                = buildInspectorPermissionCte(searchCriteria.getUserCompanyId(), searchCriteria.getCargoType());
        val tankerName = TankerNamesView.getTankerNameByDate(SHIPMENTS.TANKER_ID, SHIPMENTS.SHIPMENT_DATE);
        val childDocumentsDataField = field("child_documents_data", JSONB[].class);
        val receiptInfo = buildReceiptInfo(childDocumentsDataField);
        val transportEventDatesTransferStatus = buildCurrentRequestStatus(SHIPMENTS.ID.cast(String.class),
                inline(null, LocalDateTime.class),
                SHIPMENT_INTEGRATION_REQUEST_STATUSES,
                DataFlow.TRANSPORT_EVENT_DATES);
        val shipmentOrderContracts = CONTRACTS.as("shipment_order_contracts");
        val buyerId = coalesce(shipmentOrderContracts.CUSTOMER_ID, PAYERS.ID);
        val buyers = getCounterpartyData(buyerId, SHIPMENTS.SHIPMENT_DATE).as("buyers");

        val cargoTypeConverter = new CargoTypeConverter();
        val transferStatusConverter = new TransferStatusConverter();
        val salesMarketConverter = new SalesMarketConverter();

        var query = jooq.create()
                .withRecursive(availableMtrClasses)
                .with(inspectorPermissions)
                .select(SHIPMENTS.ID,
                        availableMtrClasses.field(CARGO_TYPE),
                        SHIPMENTS.WAYBILL_NUMBER,
                        SHIPMENTS.SHIPMENT_DATE,
                        SHIPMENT_CONDITIONS.NAME,
                        SHIPMENTS.VEHICLE_NUMBER,
                        tankerName.field(TANKER_NAME_ENGLISH),
                        SHIPMENTS.CCD,
                        SHIPMENT_STATIONS.NAME,
                        SHIPMENT_STATIONS.ENGLISH_NAME,
                        DESTINATION_STATIONS.NAME,
                        DESTINATION_STATIONS.ENGLISH_NAME,
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME,
                        SHIPMENTS.WEIGHT,
                        SHIPMENTS.WEIGHT_WITH_IMPURITIES,
                        SHIPMENTS.ROUTE_TELEGRAM_NUMBER,
                        SHIPMENTS.ARRIVAL_DATE,
                        childDocumentsDataField,
                        transportEventDatesTransferStatus.field(STATUS).as(TRANSPORT_EVENT_DATES_TRANSFER_STATUS),
                        ARRIVAL_POINTS.NAME,
                        ARRIVAL_POINTS.ENGLISH_NAME,
                        SHIPMENTS.BORDER_CROSSING_DATE,
                        BORDER_CROSSING_POINTS.NAME,
                        BORDER_CROSSING_POINTS.ENGLISH_NAME,
                        SHIPMENTS.FORWARDING_TERMINATION_DATE,
                        FORWARDING_TERMINATION_POINTS.NAME,
                        FORWARDING_TERMINATION_POINTS.ENGLISH_NAME,
                        SHIPMENTS.CONTRACT_NUMBER,
                        SHIPMENTS.DELETED,
                        SHIPMENTS.CONFIRMED,
                        SHIPMENTS.CODE,
                        SHIPMENTS.SYSTEM_SENDER,
                        SHIPMENTS.TICKET_CODE,
                        SHIPMENTS.SALES_MARKET,
                        SHIPMENTS.SHIPMENT_ORDER,
                        SHIPMENTS.SHIPMENT_REQUEST,
                        SHIPMENTS.SHIPMENT_REQUEST_POSITION,
                        SHIPMENTS.POSITION_NUMBER,
                        SHIPMENTS.ORDER_NUMBER_LUKOIL,
                        SHIPMENTS.ORDER_POSITION_LUKOIL,
                        SHIPMENTS.MOVE_CATEGORY,
                        COUNTERPARTIES.NAME,
                        COUNTERPARTIES.ENGLISH_NAME,
                        FORWARDERS.NAME,
                        FORWARDERS.ENGLISH_NAME,
                        CONSIGNEES.NAME,
                        CONSIGNEES.ENGLISH_NAME,
                        SHIPPERS.NAME,
                        SHIPPERS.ENGLISH_NAME,
                        PAYERS.NAME,
                        PAYERS.ENGLISH_NAME,
                        RESOURCE_OWNERS.NAME,
                        RESOURCE_OWNERS.ENGLISH_NAME,
                        BORDER_CROSSING_STATIONS.NAME,
                        BORDER_CROSSING_STATIONS.ENGLISH_NAME,
                        SHIPMENTS.NET_WEIGHT,
                        SHIPMENTS.QUANTITY,
                        SHIPMENTS.CERTIFICATE_OF_QUALITY,
                        SHIPMENTS.SHIPPING_DATE,
                        receiptInfo.field(RECEIPT_VALUE),
                        buyers.NAME,
                        buyers.ENGLISH_NAME)
                .from(SHIPMENTS)
                .join(SHIPMENT_CONDITIONS)
                    .on(SHIPMENTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(SHIPMENTS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .join(DESTINATION_STATIONS)
                    .on(DESTINATION_STATIONS.ID.eq(SHIPMENTS.DESTINATION_STATION_ID))
                .join(SHIPMENT_STATIONS)
                    .on(SHIPMENT_STATIONS.ID.eq(SHIPMENTS.DEPARTURE_STATION_ID))
                .join(COUNTERPARTIES)
                    .on(COUNTERPARTIES.ID.eq(SHIPMENTS.REFINERY_ID))
                .leftJoin(SHIPPERS)
                    .on(SHIPPERS.ID.eq(SHIPMENTS.SHIPPER_ID))
                .leftJoin(CONSIGNEES)
                    .on(CONSIGNEES.ID.eq(SHIPMENTS.CONSIGNEE_ID))
                .leftJoin(PAYERS)
                    .on(PAYERS.ID.eq(SHIPMENTS.PAYER_ID))
                .leftJoin(RESOURCE_OWNERS)
                    .on(RESOURCE_OWNERS.ID.eq(SHIPMENTS.RESOURCE_OWNER_ID))
                .leftJoin(FORWARDERS)
                    .on(FORWARDERS.ID.eq(SHIPMENTS.FORWARDER_ID))
                .leftJoin(ARRIVAL_POINTS)
                    .on(SHIPMENTS.ARRIVAL_POINT_ID.eq(ARRIVAL_POINTS.ID))
                .leftJoin(BORDER_CROSSING_POINTS)
                    .on(SHIPMENTS.BORDER_CROSSING_POINT_ID.eq(BORDER_CROSSING_POINTS.ID))
                .leftJoin(FORWARDING_TERMINATION_POINTS)
                    .on(SHIPMENTS.FORWARDING_TERMINATION_POINT_ID.eq(FORWARDING_TERMINATION_POINTS.ID))
                .leftJoin(BORDER_CROSSING_STATIONS)
                    .on(BORDER_CROSSING_STATIONS.ID.eq(SHIPMENTS.BORDER_CROSSING_STATION_ID))
                .leftJoin(shipmentOrderContracts)
                    .on(SHIPMENTS.ORDER_NUMBER_LUKOIL.eq(shipmentOrderContracts.CODE))
                .outerApply(receiptInfo)
                .outerApply(tankerName)
                .outerApply(transportEventDatesTransferStatus)
                .outerApply(buyers)
                .where(buildCondition(searchCriteria,
                        inspectorPermissions,
                        availableMtrClasses,
                        receiptInfo.field(RECEIPT_VALUE)));

        return query.fetch(r -> {
            String routeTelegramNumber = r.get(SHIPMENTS.ROUTE_TELEGRAM_NUMBER);
            List<DocumentInfo> shippingDocumentInfoDto = routeTelegramNumber == null
                    ? null
                    : List.of(new DocumentInfoImpl(routeTelegramNumber, null));

            BigDecimal volume = r.get(SHIPMENTS.WEIGHT);
            BigDecimal shipped = r.get(receiptInfo.field(RECEIPT_VALUE));

            BigDecimal drainDeviation = null;
            BigDecimal drainDeviationPercent = null;
            if (shipped != null) {
                drainDeviation = volume.subtract(shipped);
                drainDeviationPercent = calculateDrainDeviationPercent(drainDeviation, volume);
            }

            val shipmentPoint = RouteNodeDto.builder()
                    .name(r.get(SHIPMENT_STATIONS.NAME))
                    .englishName(r.get(SHIPMENT_STATIONS.ENGLISH_NAME))
                    .build();

            val producer = CounterpartyDto.builder()
                    .name(r.get(COUNTERPARTIES.NAME))
                    .englishName(r.get(COUNTERPARTIES.ENGLISH_NAME))
                    .build();

            return CargoMovementPrintedFormPosition.builder()
                    .cargoMovementId(r.get(SHIPMENTS.ID))
                    .transportEventDatesStatus(r.get(TRANSPORT_EVENT_DATES_TRANSFER_STATUS, transferStatusConverter))
                    .cargoType(r.get(availableMtrClasses.field(CARGO_TYPE), cargoTypeConverter))
                    .shipmentCondition(r.get(SHIPMENT_CONDITIONS.NAME))
                    .documentNumber(r.get(SHIPMENTS.WAYBILL_NUMBER))
                    .documentDate(DateUtils.convertToDate(r.get(SHIPMENTS.SHIPMENT_DATE)))
                    .vehicleNumber(r.get(SHIPMENTS.VEHICLE_NUMBER))
                    .tankerName(r.get(tankerName.field(TANKER_NAME_ENGLISH)))
                    .shipmentPoints(List.of(shipmentPoint))
                    .operationPoint(buildNameHolder(r, SHIPMENT_STATIONS.NAME, SHIPMENT_STATIONS.ENGLISH_NAME))
                    .destinationPoint(buildNameHolder(r, DESTINATION_STATIONS.NAME, DESTINATION_STATIONS.ENGLISH_NAME))
                    .product(buildNameHolder(r,
                            MATERIAL_TECHNICAL_RESOURCES.NAME,
                            MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME))
                    .producers(List.of(producer))
                    .netMassInTons(volume)
                    .grossMassInTons(r.get(SHIPMENTS.WEIGHT_WITH_IMPURITIES))
                    .ccdNumber(r.get(SHIPMENTS.CCD))
                    .childDocuments(extractChildDocuments(r, childDocumentsDataField).getChildDocuments())
                    .arrivalDate(DateUtils.convertToDate(r.get(SHIPMENTS.ARRIVAL_DATE)))
                    .arrivalPoint(buildNameHolder(r, ARRIVAL_POINTS.NAME, ARRIVAL_POINTS.ENGLISH_NAME))
                    .borderCrossingDate(DateUtils.convertToDate(r.get(SHIPMENTS.BORDER_CROSSING_DATE)))
                    .borderCrossingPoint(buildNameHolder(r,
                            BORDER_CROSSING_POINTS.NAME,
                            BORDER_CROSSING_POINTS.ENGLISH_NAME))
                    .forwardingTerminationDate(DateUtils.convertToDate(r.get(SHIPMENTS.FORWARDING_TERMINATION_DATE)))
                    .forwardingTerminationPoint(buildNameHolder(r,
                            FORWARDING_TERMINATION_POINTS.NAME,
                            FORWARDING_TERMINATION_POINTS.ENGLISH_NAME))
                    .salesContractNumber(r.get(SHIPMENTS.CONTRACT_NUMBER))
                    .routeTelegrams(shippingDocumentInfoDto)
                    .drainDeviation(drainDeviation)
                    .drainDeviationPercent(drainDeviationPercent)
                    .deleted(r.get(SHIPMENTS.DELETED))
                    .confirmed(r.get(SHIPMENTS.CONFIRMED))
                    .code(r.get(SHIPMENTS.CODE))
                    .systemSender(r.get(SHIPMENTS.SYSTEM_SENDER))
                    .ticketCode(r.get(SHIPMENTS.TICKET_CODE))
                    .salesMarket(r.get(SHIPMENTS.SALES_MARKET, salesMarketConverter))
                    .shipmentOrder(r.get(SHIPMENTS.SHIPMENT_ORDER))
                    .shipmentRequest(r.get(SHIPMENTS.SHIPMENT_REQUEST))
                    .shipmentOrderPosition(r.get(SHIPMENTS.POSITION_NUMBER))
                    .shipmentRequestPosition(r.get(SHIPMENTS.SHIPMENT_REQUEST_POSITION))
                    .orderNumberLukoil(r.get(SHIPMENTS.ORDER_NUMBER_LUKOIL))
                    .orderPositionLukoil(r.get(SHIPMENTS.ORDER_POSITION_LUKOIL))
                    .borderCrossingStation(buildNameHolder(r,
                            BORDER_CROSSING_STATIONS.NAME,
                            BORDER_CROSSING_STATIONS.ENGLISH_NAME))
                    .moveCategory(r.get(SHIPMENTS.MOVE_CATEGORY))
                    .shipper(buildNameHolder(r, SHIPPERS.NAME, SHIPPERS.ENGLISH_NAME))
                    .forwarder(buildNameHolder(r, FORWARDERS.NAME, FORWARDERS.ENGLISH_NAME))
                    .payer(buildNameHolder(r, PAYERS.NAME, PAYERS.ENGLISH_NAME))
                    .consignee(buildNameHolder(r, CONSIGNEES.NAME, CONSIGNEES.ENGLISH_NAME))
                    .resourceOwner(buildNameHolder(r, RESOURCE_OWNERS.NAME, RESOURCE_OWNERS.ENGLISH_NAME))
                    .netWeight(r.get(SHIPMENTS.NET_WEIGHT))
                    .quantity(r.get(SHIPMENTS.QUANTITY))
                    .certificateOfQuality(r.get(SHIPMENTS.CERTIFICATE_OF_QUALITY))
                    .shippingDate(DateUtils.convertToDate(r.get(SHIPMENTS.SHIPPING_DATE)))
                    .buyers(buildBuyers(r, buyers))
                    .build();
        });
    }

    private List<CargoMovementPrintedFormPosition> getTransshipmentActsForDocumentRegister(
            @NonNull CargoMovementSearchCriteria searchCriteria) {

        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val inspectorPermissions
                = buildInspectorPermissionCte(searchCriteria.getUserCompanyId(), searchCriteria.getCargoType());
        val currentRequestStatus = buildCurrentRequestStatus(TRANSSHIPMENT_ACTS.ID.cast(String.class),
                TRANSSHIPMENT_ACTS.APPROVAL_STATUS_TIMESTAMP,
                TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES,
                DataFlow.ACTS);
        val defaultStatusValues = buildDefaultTransferStatusValues();
        val additionalDocumentsRequestStatus = buildAdditionalDocumentsRequestStatus(TRANSSHIPMENT_ACTS.ID,
                TRANSSHIPMENT_ACTS.ADDITIONAL_DOCUMENTS_VERSION);
        val additionalDocumentsTransferStatusField
                = getAdditionalDocumentsTransferStatusField(additionalDocumentsRequestStatus);
        val previousShoulderDeviation = buildPreviousShoulderDeviation(TRANSSHIPMENT_ACTS.ID);
        val loadingOrdersInfo = buildLoadingOrdersInfo();
        val additionalVolumes = buildTransshipmentActAdditionalVolumes(TRANSSHIPMENT_ACTS.ID);
        val positionsInfo = buildPositionsInfo();
        val deletionInfo = buildDeletionInfo(TRANSSHIPMENT_ACTS.ID);
        val stampDatesInfo = buildStampDatesInfo();
        val childDocumentsDataField = field("child_documents_data", JSONB[].class);
        val childDocuments = buildChildDocuments(TRANSSHIPMENT_ACTS.ID, childDocumentsDataField);
        val actTankerloads = buildActTankerloads(searchCriteria.getReportDataType());
        val transportEventDatesTransferStatus = buildCurrentRequestStatus(TRANSSHIPMENT_ACTS.ID.cast(String.class),
                inline(null, LocalDateTime.class),
                TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES,
                DataFlow.ACT_TRANSPORT_EVENT_DATES);
        val subsoilTractsVolumesWithLicenceField = field("subsoil_tract_volume_with_licence_info", JSON.class);
        val subsoilTractsVolumesWithLicence = buildSubsoilTractVolumeWithLicenceForActs(TRANSSHIPMENT_ACTS.ID,
                subsoilTractsVolumesWithLicenceField);
        val tankerName = TankerNamesView.getTankerNameByDate(TRANSSHIPMENT_ACTS.TANKER_ID, TRANSSHIPMENT_ACTS.DATE);
        val actVolume = when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACTS.VALUE.multiply(getConversionRate(KG, TON)))
                .otherwise(TRANSSHIPMENT_ACTS.VALUE);

        val cargoTypeConverter = new CargoTypeConverter();
        val transferStatusConverter = new TransferStatusConverter();
        val approvalStatusConverter = new ApprovalStatusConverter();
        val salesOrderBuyerData = getCounterpartyData(CONTRACTS.CUSTOMER_ID, TRANSSHIPMENT_ACTS.DATE)
                .as("sales_order_buyer_data");
        val buyers = getBuyers(CONTRACTS.CUSTOMER_ID, salesOrderBuyerData, positionsInfo.field(BUYERS));

        var query = jooq.create()
                .withRecursive(availableMtrClasses)
                .with(inspectorPermissions)
                .select(TRANSSHIPMENT_ACTS.ID,
                        availableMtrClasses.field(CARGO_TYPE),
                        currentRequestStatus.field(STATUS),
                        TRANSSHIPMENT_ACTS.APPROVAL_STATUS,
                        TRANSSHIPMENT_ACT_TYPES.NAME,
                        TRANSSHIPMENT_ACTS.VALUE,
                        TRANSSHIPMENT_ACTS.NUMBER,
                        TRANSSHIPMENT_ACTS.DATE,
                        TRANSSHIPMENT_ACTS.DELIVERY_DATE,
                        TRANSSHIPMENT_ACTS.VEHICLE_NUMBER,
                        SHIPMENT_CONDITIONS.NAME,
                        tankerName.field(TANKER_NAME_ENGLISH),
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME,
                        OPERATION_STATIONS.NAME,
                        OPERATION_STATIONS.ENGLISH_NAME,
                        DESTINATION_STATIONS.NAME,
                        DESTINATION_STATIONS.ENGLISH_NAME,
                        subsoilTractsVolumesWithLicence.field(subsoilTractsVolumesWithLicenceField),
                        transportEventDatesTransferStatus.field(STATUS).as(TRANSPORT_EVENT_DATES_TRANSFER_STATUS),
                        additionalDocumentsRequestStatus.field(STATUS).as(ADDITIONAL_DOCUMENTS_TRANSFER_STATUS),
                        TRANSSHIPMENT_ACTS.ARRIVAL_DATE,
                        TRANSSHIPMENT_ACTS.DOCUMENT_VALUE,
                        UOMS.CODE,
                        TRANSSHIPMENT_ACTS.VALUE,
                        positionsInfo.field(DEPARTURE_POINTS),
                        positionsInfo.field(PRODUCERS),
                        childDocuments.field(VOLUME_VALUE),
                        previousShoulderDeviation.field(VALUE),
                        additionalVolumes.field(MASS_GOST),
                        additionalVolumes.field(MASS_GROSS),
                        additionalVolumes.field(BARREL_VOLUME),
                        childDocumentsDataField,
                        loadingOrdersInfo.field(LOADING_ORDERS),
                        stampDatesInfo.field(STAMP_DATES),
                        ARRIVAL_POINTS.NAME,
                        ARRIVAL_POINTS.ENGLISH_NAME,
                        BORDER_CROSSING_POINTS.NAME,
                        BORDER_CROSSING_POINTS.ENGLISH_NAME,
                        TRANSSHIPMENT_ACTS.BORDER_CROSSING_DATE,
                        FORWARDING_TERMINATION_POINTS.NAME,
                        FORWARDING_TERMINATION_POINTS.ENGLISH_NAME,
                        TRANSSHIPMENT_ACTS.FORWARDING_TERMINATION_DATE,
                        actTankerloads.field(TANKERLOADS_DATA).as(TANKERLOADS_DATA),
                        positionsInfo.field(PURCHASE_CONTRACTS),
                        positionsInfo.field(CUSTOMS_CARGO_DECLARATIONS),
                        positionsInfo.field(LINKED_PLAN_BATCHES),
                        positionsInfo.field(ROUTE_TELEGRAMS),
                        getContractNumberField(CONTRACTS).as(CONTRACT_REGISTRY_NUMBER),
                        coalesce(positionsInfo.field(SALES_CONTRACTS), positionsInfo.field(SHIPMENTS_CONTRACT))
                                .as(SALES_CONTRACTS),
                        deletionInfo.field(DELETED),
                        buyers)
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACT_TYPES.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .join(defaultStatusValues).on(
                        (defaultStatusValues.field(STATUS).eq(TransferStatus.UNAVAILABLE.name())
                                .and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS.eq(ApprovalStatus.DRAFT.name())))
                                .or(defaultStatusValues.field(STATUS).eq(TransferStatus.ACTUAL_VERSION_NOT_SENT.name())
                                        .and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS.notEqual(ApprovalStatus.DRAFT.name()))))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(TRANSSHIPMENT_ACTS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACTS.UOM_ID.eq(UOMS.ID))
                .join(OPERATION_STATIONS)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(OPERATION_STATIONS.ID))
                .leftJoin(DESTINATION_STATIONS)
                    .on(DESTINATION_STATIONS.ID.eq(TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID))
                .leftJoin(loadingOrdersInfo)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(loadingOrdersInfo.field(ID)))
                .leftJoin(stampDatesInfo)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(stampDatesInfo.field(ID)))
                .leftJoin(ARRIVAL_POINTS)
                    .on(TRANSSHIPMENT_ACTS.ARRIVAL_POINT_ID.eq(ARRIVAL_POINTS.ID))
                .leftJoin(BORDER_CROSSING_POINTS)
                    .on(TRANSSHIPMENT_ACTS.BORDER_CROSSING_POINT_ID.eq(BORDER_CROSSING_POINTS.ID))
                .leftJoin(FORWARDING_TERMINATION_POINTS)
                    .on(TRANSSHIPMENT_ACTS.FORWARDING_TERMINATION_POINT_ID.eq(FORWARDING_TERMINATION_POINTS.ID))
                .leftJoin(CONTRACTS)
                    .on(CONTRACTS.ID.eq(TRANSSHIPMENT_ACTS.SALES_ORDER_ID))
                .crossApply(deletionInfo)
                .outerApply(currentRequestStatus)
                .outerApply(tankerName)
                .outerApply(childDocuments)
                .outerApply(subsoilTractsVolumesWithLicence)
                .outerApply(transportEventDatesTransferStatus)
                .outerApply(additionalDocumentsRequestStatus)
                .outerApply(positionsInfo)
                .outerApply(additionalVolumes)
                .outerApply(actTankerloads)
                .outerApply(previousShoulderDeviation)
                .outerApply(salesOrderBuyerData)
                .where(TransshipmentActQueriesUtils.buildCondition(searchCriteria,
                        inspectorPermissions,
                        availableMtrClasses,
                        defaultStatusValues.field(STATUS),
                        currentRequestStatus.field(STATUS),
                        additionalDocumentsTransferStatusField,
                        deletionInfo.field(DELETED),
                        positionsInfo.field(MARKETS),
                        actVolume,
                        childDocuments.field(VOLUME_VALUE)));

        return query.fetch(r -> {
            String uomCode = r.get(UOMS.CODE);
            BigDecimal volume = Optional.ofNullable(r.get(TRANSSHIPMENT_ACTS.VALUE))
                    .map(v -> v.multiply(getConversionRate(uomCode, TON)))
                    .orElse(BigDecimal.ZERO);
            BigDecimal documentValue = r.get(TRANSSHIPMENT_ACTS.DOCUMENT_VALUE);
            MassComparisonStatus massComparisonStatus = resolveMassComparisonStatus(volume, documentValue);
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

            return CargoMovementPrintedFormPosition.builder()
                    .cargoMovementId(r.get(TRANSSHIPMENT_ACTS.ID))
                    .cargoType(r.get(availableMtrClasses.field(CARGO_TYPE), cargoTypeConverter))
                    .transferStatus(r.get(STATUS, transferStatusConverter))
                    .status(r.get(TRANSSHIPMENT_ACTS.APPROVAL_STATUS, approvalStatusConverter))
                    .transportEventDatesStatus(r.get(TRANSPORT_EVENT_DATES_TRANSFER_STATUS, transferStatusConverter))
                    .additionalDocumentsTransferStatus(
                            r.get(ADDITIONAL_DOCUMENTS_TRANSFER_STATUS, transferStatusConverter))
                    .massComparisonStatus(massComparisonStatus)
                    .documentType(r.get(TRANSSHIPMENT_ACT_TYPES.NAME))
                    .documentNumber(r.get(TRANSSHIPMENT_ACTS.NUMBER))
                    .documentDate(DateUtils.convertToDate(r.get(TRANSSHIPMENT_ACTS.DATE)))
                    .deliveryDate(DateUtils.convertToDate(r.get(TRANSSHIPMENT_ACTS.DELIVERY_DATE)))
                    .vehicleNumber(r.get(TRANSSHIPMENT_ACTS.VEHICLE_NUMBER))
                    .tankerName(r.get(tankerName.field(TANKER_NAME_ENGLISH)))
                    .shipmentCondition(r.get(SHIPMENT_CONDITIONS.NAME))
                    .product(buildNameHolder(r,
                            MATERIAL_TECHNICAL_RESOURCES.NAME,
                            MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME))
                    .operationPoint(buildNameHolder(r, OPERATION_STATIONS.NAME, OPERATION_STATIONS.ENGLISH_NAME))
                    .destinationPoint(buildNameHolder(r, DESTINATION_STATIONS.NAME, DESTINATION_STATIONS.ENGLISH_NAME))
                    .subsoilTracts(
                            Optional.ofNullable(
                                    r.get(subsoilTractsVolumesWithLicence.field(subsoilTractsVolumesWithLicenceField),
                                            SubsoilTractVolumeWithLicenceInfo[].class))
                            .map(List::of)
                            .orElse(null))
                    .arrivalDate(DateUtils.convertToDate(r.get(TRANSSHIPMENT_ACTS.ARRIVAL_DATE)))
                    .shipmentPoints(buildShipmentPoints(r))
                    .producers(buildManufacturers(r))
                    .netMassInTons(volume)
                    .uomCode(uomCode)
                    .netMassInTonsByGost(r.get(additionalVolumes.field(MASS_GOST)))
                    .grossMassInTons(r.get(additionalVolumes.field(MASS_GROSS)))
                    .grossVolumeInBarrels(r.get(additionalVolumes.field(BARREL_VOLUME)))
                    .remains(remains)
                    .drainDeviation(drainDeviation)
                    .drainDeviationPercent(drainDeviationPercent)
                    .previousShoulderDeviation(r.get(previousShoulderDeviation.field(VALUE)))
                    .childDocuments(extractChildDocuments(r, childDocumentsDataField).getChildDocuments())
                    .loadingOrdersInfo(collectLoadingOrdersInfo(r))
                    .stampDatesInfo(r.get(stampDatesInfo.field(STAMP_DATES)))
                    .arrivalPoint(buildNameHolder(r, ARRIVAL_POINTS.NAME, ARRIVAL_POINTS.ENGLISH_NAME))
                    .borderCrossingDate(DateUtils.convertToDate(r.get(TRANSSHIPMENT_ACTS.BORDER_CROSSING_DATE)))
                    .borderCrossingPoint(buildNameHolder(r,
                            BORDER_CROSSING_POINTS.NAME,
                            BORDER_CROSSING_POINTS.ENGLISH_NAME))
                    .forwardingTerminationDate(
                            DateUtils.convertToDate(r.get(TRANSSHIPMENT_ACTS.FORWARDING_TERMINATION_DATE)))
                    .forwardingTerminationPoint(buildNameHolder(r,
                            FORWARDING_TERMINATION_POINTS.NAME,
                            FORWARDING_TERMINATION_POINTS.ENGLISH_NAME))
                    .nominationPositionsInfo(buildNominationPositions(r).getInfo())
                    .salesContractNumber(r.get(SALES_CONTRACTS))
                    .purchaseContractNumber(r.get(positionsInfo.field(PURCHASE_CONTRACTS)))
                    .salesOrder(r.get(CONTRACT_REGISTRY_NUMBER))
                    .ccdNumber(r.get(positionsInfo.field(CUSTOMS_CARGO_DECLARATIONS)))
                    .planBatches(buildPlanBatchInfo(r))
                    .routeTelegrams(buildShippingDocumentInfo(r))
                    .buyers(buildBuyers(r))
                    .build();
        });
    }

    private List<DocumentInfo> buildPlanBatchInfo(Record row) {
        TransshipmentActQueriesUtils.PlanBatchInfo[] planBatchesData =
                row.get(LINKED_PLAN_BATCHES, TransshipmentActQueriesUtils.PlanBatchInfo[].class);

        if (planBatchesData != null && planBatchesData.length > 0) {
            return Arrays.stream(planBatchesData)
                    .filter(p -> p.getId() != null)
                    .sorted(Comparator.comparing(TransshipmentActQueriesUtils.PlanBatchInfo::getId))
                    .map(p -> new DocumentInfoImpl(String.valueOf(p.getId()), p.getPlanBatchDate()))
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }

    private List<DocumentInfo> buildShippingDocumentInfo(Record row) {
        TransshipmentActQueriesUtils.PlanBatchInfo[] planBatchesData =
                row.get(LINKED_PLAN_BATCHES, TransshipmentActQueriesUtils.PlanBatchInfo[].class);

        if (planBatchesData != null && planBatchesData.length > 0) {
            return Arrays.stream(planBatchesData)
                    .filter(p -> p.getRouteTelegramNumber() != null && p.getRouteTelegramDate() != null)
                    .sorted(Comparator.comparing(TransshipmentActQueriesUtils.PlanBatchInfo::getId))
                    .map(s -> new DocumentInfoImpl(s.getRouteTelegramNumber(), s.getRouteTelegramDate()))
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }
}
