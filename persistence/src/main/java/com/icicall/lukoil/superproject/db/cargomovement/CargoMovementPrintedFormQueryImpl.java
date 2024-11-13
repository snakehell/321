package com.icicall.lukoil.superproject.db.cargomovement;

import com.icicall.lukoil.superproject.application.cargomovement.CargoMovementPrintedFormQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.printedform.CargoMovementPrintedForm;
import com.icicall.lukoil.superproject.common.web.cargomovement.printedform.CargoMovementPrintedFormPosition;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.OilQualityIndicator;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadData;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import com.icicall.lukoil.superproject.db.converters.TransferStatusConverter;
import com.icicall.lukoil.superproject.db.tables.Contracts;
import com.icicall.lukoil.superproject.db.tables.RouteNodes;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActs;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import com.icicall.lukoil.superproject.domain.main.EntityCodeType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUESTS;
import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_CODES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.cargomovement.ShipmentsInfoView.SHIPMENT_ID;
import static com.icicall.lukoil.superproject.db.cargomovement.ShipmentsInfoView.buildReceiptInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.ShipmentsInfoView.getReceiptValue;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.VEHICLE_NUMBER;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.VOLUME_VALUE;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildCondition;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildDeletionInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildTransshipmentInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.buildAdditionalDocumentsRequestStatus;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.buildDefaultTransferStatusValues;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.getAdditionalDocumentsTransferStatusField;
import static com.icicall.lukoil.superproject.db.transshipmentacts.TransshipmentActPositionsAdditionalVolumeView.buildTransshipmentActPositionsAdditionalVolumes;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.buildInspectorPermissionCte;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.BARREL_VOLUME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CHLORINE_SALTS_MASS_CONCENTRATION;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CHLORINE_SALTS_MASS_PERCENTAGE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DELETED;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DOCUMENT_DATE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DOCUMENT_NUMBER;
import static com.icicall.lukoil.superproject.db.views.JooqFields.GROSS_MASS_IN_TONS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GOST;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NET_MASS_IN_TONS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NET_MASS_IN_TONS_BY_GOST;
import static com.icicall.lukoil.superproject.db.views.JooqFields.OIL_DENSITY_AT_15_DEGREES;
import static com.icicall.lukoil.superproject.db.views.JooqFields.OIL_DENSITY_AT_20_DEGREES;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ROUTE_TELEGRAM_NUMBER;
import static com.icicall.lukoil.superproject.db.views.JooqFields.SEDIMENTS_MASS_PERCENTAGE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.SULFUR_MASS_PERCENTAGE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.WATER_MASS_PERCENTAGE;
import static com.icicall.lukoil.superproject.db.views.ShipmentRestrictionView.buildShipmentRestriction;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.ERROR;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.FAILED_TRANSFER;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.NOT_VALID_TO_TRANSFER;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.POSTED;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.SENT;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.SKIPPED_TRANSFER;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.SUCCESS;
import static com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus.Status.UNKNOWN;
import static org.jooq.impl.DSL.boolOr;
import static org.jooq.impl.DSL.castNull;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.partitionBy;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoMovementPrintedFormQueryImpl implements CargoMovementPrintedFormQuery {

    private static final RouteNodes SHIPMENT_STATIONS = ROUTE_NODES.as("SHIPMENT_STATIONS");
    private static final RouteNodes OPERATION_STATIONS = ROUTE_NODES.as("OPERATION_STATIONS");
    private static final RouteNodes DESTINATION_STATIONS = ROUTE_NODES.as("DESTINATION_STATIONS");
    private static final TransshipmentActs PREVIOUS_ACTS = TRANSSHIPMENT_ACTS.as("PREVIOUS_ACTS");

    private static final Contracts SALES_CONTRACTS = CONTRACTS.as("SALES_CONTRACTS");

    private static final Field<String> APPROVAL_STATUS = field("APPROVAL_STATUS", String.class);
    private static final Field<String> DOCUMENT_TYPE = field("DOCUMENT_TYPE", String.class);
    private static final Field<String> SHIPMENT_CONDITION = field("SHIPMENT_CONDITION", String.class);
    private static final Field<String> TANKER_NAME = field("TANKER_NAME", String.class);
    private static final Field<String> CCD_NUMBER = field("CCD_NUMBER", String.class);
    private static final Field<String> SHIPMENT_POINT = field("SHIPMENT_POINT", String.class);
    private static final Field<String> OPERATION_POINT = field("OPERATION_POINT", String.class);
    private static final Field<String> DESTINATION_POINT = field("DESTINATION_POINT", String.class);
    private static final Field<String> PRODUCT_NAME = field("PRODUCT_NAME", String.class);
    private static final Field<String> PREVIOUS_ACT_NUMBER = field("PREVIOUS_ACT_NUMBER", String.class);
    private static final Field<LocalDate> PREVIOUS_ACT_DATE = field("PREVIOUS_ACT_DATE", LocalDate.class);
    private static final Field<String> PREVIOUS_ACT_VEHICLE_NUMBER = field("PREVIOUS_ACT_VEHICLE_NUMBER", String.class);
    private static final Field<String> UOM_CODE = field("UOM_CODE", String.class);
    private static final Field<BigDecimal> GROSS_VOLUME_IN_BARRELS = field("GROSS_VOLUME_IN_BARRELS", BigDecimal.class);
    private static final Field<String> SHIPMENT_DOCUMENT_NUMBER = field("SHIPMENT_DOCUMENT_NUMBER", String.class);
    private static final Field<String> VEHICLE_ON_SHIPMENT = field("VEHICLE_ON_SHIPMENT", String.class);
    private static final Field<LocalDate> SHIPMENT_DATE = field("SHIPMENT_DATE", LocalDate.class);
    private static final Field<Integer> PLAN_BATCH_NUMBER = field("PLAN_BATCH_NUMBER", Integer.class);
    private static final Field<LocalDate> PLAN_BATCH_DATE = field("PLAN_BATCH_DATE", LocalDate.class);
    private static final Field<String> CONVERSION_TABLE_NUMBER = field("CONVERSION_TABLE_NUMBER", String.class);
    private static final Field<String> ENTITY_ID = field("ENTITY_ID", String.class);
    private static final Field<UUID> POSITION_ID = field("POSITION_ID", UUID.class);
    private static final Field<LocalDateTime> INTEGRATION_VERSION = field("INTEGRATION_VERSION", LocalDateTime.class);
    private static final Field<String> ACT_INTEGRATION_STATUS = field("ACT_INTEGRATION_STATUS", String.class);
    private static final Field<String> POSITION_INTEGRATION_STATUS = field("POSITION_INTEGRATION_STATUS", String.class);
    private static final Field<String> POSITION_INTEGRATION_MESSAGE =
            field("POSITION_INTEGRATION_MESSAGE", String.class);
    private static final Field<UUID> TANKERLOAD_ID = field("TANKERLOAD_ID", UUID.class);
    private static final Field<LocalDate> TANKERLOAD_SHIPPING_DATE_SINCE =
            field("TANKERLOAD_SHIPPING_DATE_SINCE", LocalDate.class);
    private static final Field<LocalDate> TANKERLOAD_SHIPPING_DATE_TILL =
            field("TANKERLOAD_SHIPPING_DATE_TILL", LocalDate.class);
    private static final Field<String> TANKERLOAD_LOADING_ORDER_POSITION =
            field("TANKERLOAD_LOADING_ORDER_POSITION", String.class);

    Jooq jooq;

    @Override
    public CargoMovementPrintedForm perform(@NonNull CargoMovementSearchCriteria searchCriteria) {

        List<CargoMovementPrintedFormPosition> positions = searchCriteria.getReportDataType() == ReportDataType.SHIPMENT
                ? getShipments(searchCriteria)
                : getTransshipmentActs(searchCriteria);

        return CargoMovementPrintedForm.builder()
                .sinceDate(searchCriteria.getSinceDate())
                .tillDate(searchCriteria.getTillDate())
                .reportDataType(searchCriteria.getReportDataType())
                .positions(positions)
                .build();
    }

    private List<CargoMovementPrintedFormPosition> getShipments(@NonNull CargoMovementSearchCriteria searchCriteria) {
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val inspectorPermissions
                = buildInspectorPermissionCte(searchCriteria.getUserCompanyId(), searchCriteria.getCargoType());
        val shipmentConditionsRestriction = buildShipmentRestriction(searchCriteria.getUsername());
        val tankerName = TankerNamesView.getTankerNameByDate(SHIPMENTS.TANKER_ID, SHIPMENTS.SHIPMENT_DATE);
        val receiptInfo = buildReceiptInfo();
        val receiptValue = getReceiptValue(receiptInfo);

        val cargoTypeConverter = new CargoTypeConverter();
        val transferStatusConverter = new TransferStatusConverter();

        var query = jooq.create()
                .withRecursive(availableMtrClasses)
                .with(inspectorPermissions)
                .select(SHIPMENTS.ID.as(ID),
                        availableMtrClasses.field(CARGO_TYPE).as(CARGO_TYPE),
                        castNull(String.class).as(POSITION_INTEGRATION_STATUS),
                        castNull(String.class).as(POSITION_INTEGRATION_MESSAGE),
                        castNull(String.class).as(APPROVAL_STATUS),
                        castNull(String.class).as(DOCUMENT_TYPE),
                        SHIPMENTS.WAYBILL_NUMBER.as(DOCUMENT_NUMBER),
                        SHIPMENTS.SHIPMENT_DATE.as(DOCUMENT_DATE),
                        shipmentConditionsRestriction.field(SHIPMENT_CONDITIONS.NAME).as(SHIPMENT_CONDITION),
                        SHIPMENTS.VEHICLE_NUMBER.as(VEHICLE_NUMBER),
                        tankerName.field(TANKER_NAME_ENGLISH).as(TANKER_NAME),
                        castNull(UUID.class).as(TANKERLOAD_ID),
                        castNull(String.class).as(TANKERLOAD_SHIPPING_DATE_SINCE),
                        castNull(String.class).as(TANKERLOAD_SHIPPING_DATE_TILL),
                        castNull(String.class).as(TANKERLOAD_LOADING_ORDER_POSITION),
                        SHIPMENTS.CCD.as(CCD_NUMBER),
                        SHIPMENT_STATIONS.NAME.as(SHIPMENT_POINT),
                        SHIPMENT_STATIONS.NAME.as(OPERATION_POINT),
                        DESTINATION_STATIONS.NAME.as(DESTINATION_POINT),
                        MATERIAL_TECHNICAL_RESOURCES.NAME.as(PRODUCT_NAME),
                        inline(false).as(DELETED),
                        castNull(String.class).as(PREVIOUS_ACT_NUMBER),
                        castNull(LocalDate.class).as(PREVIOUS_ACT_DATE),
                        castNull(String.class).as(PREVIOUS_ACT_VEHICLE_NUMBER),
                        SHIPMENTS.WEIGHT.as(NET_MASS_IN_TONS),
                        castNull(String.class).as(UOM_CODE),
                        SHIPMENTS.WEIGHT_WITH_IMPURITIES.as(GROSS_MASS_IN_TONS),
                        castNull(BigDecimal.class).as(NET_MASS_IN_TONS_BY_GOST),
                        castNull(BigDecimal.class).as(GROSS_VOLUME_IN_BARRELS),
                        castNull(String.class).as(SHIPMENT_DOCUMENT_NUMBER),
                        castNull(String.class).as(VEHICLE_ON_SHIPMENT),
                        castNull(LocalDate.class).as(SHIPMENT_DATE),
                        castNull(String.class).as(PLAN_BATCH_NUMBER),
                        castNull(LocalDate.class).as(PLAN_BATCH_DATE),
                        SHIPMENTS.ROUTE_TELEGRAM_NUMBER.as(ROUTE_TELEGRAM_NUMBER),
                        castNull(String.class).as(CONVERSION_TABLE_NUMBER),
                        castNull(BigDecimal.class).as(OIL_DENSITY_AT_15_DEGREES),
                        castNull(BigDecimal.class).as(OIL_DENSITY_AT_20_DEGREES),
                        castNull(BigDecimal.class).as(WATER_MASS_PERCENTAGE),
                        castNull(BigDecimal.class).as(SEDIMENTS_MASS_PERCENTAGE),
                        castNull(BigDecimal.class).as(SULFUR_MASS_PERCENTAGE),
                        castNull(BigDecimal.class).as(CHLORINE_SALTS_MASS_PERCENTAGE),
                        castNull(BigDecimal.class).as(CHLORINE_SALTS_MASS_CONCENTRATION))
                .from(SHIPMENTS)
                .join(shipmentConditionsRestriction)
                    .on(SHIPMENTS.SHIPMENT_CONDITION_ID.eq(shipmentConditionsRestriction.field(SHIPMENT_CONDITIONS.ID)))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(SHIPMENTS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .join(DESTINATION_STATIONS)
                    .on(DESTINATION_STATIONS.ID.eq(SHIPMENTS.DESTINATION_STATION_ID))
                .join(SHIPMENT_STATIONS)
                    .on(SHIPMENT_STATIONS.ID.eq(SHIPMENTS.DEPARTURE_STATION_ID))
                .leftJoin(receiptInfo)
                    .on(receiptInfo.field(SHIPMENT_ID).eq(SHIPMENTS.ID))
                .outerApply(tankerName)
                .where(ShipmentsInfoView.buildCondition(searchCriteria,
                        inspectorPermissions,
                        availableMtrClasses,
                        receiptValue));

        return query.fetch(row -> convert(row, cargoTypeConverter, transferStatusConverter));
    }

    private List<CargoMovementPrintedFormPosition> getTransshipmentActs(
            @NonNull CargoMovementSearchCriteria searchCriteria) {

        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val inspectorPermissions
                = buildInspectorPermissionCte(searchCriteria.getUserCompanyId(), searchCriteria.getCargoType());
        val shipmentConditionsRestriction = buildShipmentRestriction(searchCriteria.getUsername());

        val currentRequestStatus = buildIntegrationRequestStatuses();
        val defaultStatusValues = buildDefaultTransferStatusValues();
        val versionStatus = when(
                currentRequestStatus.field(INTEGRATION_VERSION).eq(TRANSSHIPMENT_ACTS.APPROVAL_STATUS_TIMESTAMP),
                currentRequestStatus.field(POSITION_INTEGRATION_STATUS));
        val positionIntegrationStatus = coalesce(versionStatus, defaultStatusValues.field(STATUS));
        val additionalDocumentsRequestStatus = buildAdditionalDocumentsRequestStatus(TRANSSHIPMENT_ACTS.ID,
                TRANSSHIPMENT_ACTS.ADDITIONAL_DOCUMENTS_VERSION);
        val additionalDocumentsTransferStatusField
                = getAdditionalDocumentsTransferStatusField(additionalDocumentsRequestStatus);

        val positionDeparturePointId = coalesce(PREVIOUS_ACTS.TRANSSHIPMENT_POINT_ID,
                PLAN_BATCHES.DEPARTURE_POINT_ID,
                SHIPMENTS.DEPARTURE_STATION_ID);

        val additionalVolumes = buildTransshipmentActPositionsAdditionalVolumes(TRANSSHIPMENT_ACT_POSITIONS.ID);

        val deletionInfo = buildDeletionInfo(TRANSSHIPMENT_ACTS.ID);

        val transshipmentInfo = buildTransshipmentInfo();

        ReportDataType dataType = searchCriteria.getReportDataType();

        val tankerName = TankerNamesView.getTankerNameByDate(TRANSSHIPMENT_ACTS.TANKER_ID, TRANSSHIPMENT_ACTS.DATE);
        val shipmentTankerName = TankerNamesView.getTankerNameByDate(SHIPMENTS.TANKER_ID, SHIPMENTS.SHIPMENT_DATE);
        val actVolume = when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACTS.VALUE.multiply(getConversionRate(KG, TON)))
                .otherwise(TRANSSHIPMENT_ACTS.VALUE);

        val cargoTypeConverter = new CargoTypeConverter();
        val transferStatusConverter = new TransferStatusConverter();

        var query = jooq.create()
                .withRecursive(availableMtrClasses)
                .with(inspectorPermissions)
                .select(TRANSSHIPMENT_ACTS.ID.as(ID),
                        availableMtrClasses.field(CARGO_TYPE).as(CARGO_TYPE),
                        positionIntegrationStatus.as(POSITION_INTEGRATION_STATUS),
                        currentRequestStatus.field(POSITION_INTEGRATION_MESSAGE).as(POSITION_INTEGRATION_MESSAGE),
                        TRANSSHIPMENT_ACTS.APPROVAL_STATUS.as(APPROVAL_STATUS),
                        TRANSSHIPMENT_ACT_TYPES.NAME.as(DOCUMENT_TYPE),
                        TRANSSHIPMENT_ACTS.NUMBER.as(DOCUMENT_NUMBER),
                        TRANSSHIPMENT_ACTS.DATE.as(DOCUMENT_DATE),
                        TRANSSHIPMENT_ACTS.VEHICLE_NUMBER.as(VEHICLE_NUMBER),
                        shipmentConditionsRestriction.field(SHIPMENT_CONDITIONS.NAME).as(SHIPMENT_CONDITION),
                        tankerName.field(TANKER_NAME_ENGLISH).as(TANKER_NAME),
                        TANKERLOADS.ID.as(TANKERLOAD_ID),
                        TANKERLOADS.SHIPPING_DATE_SINCE.as(TANKERLOAD_SHIPPING_DATE_SINCE),
                        TANKERLOADS.SHIPPING_DATE_TILL.as(TANKERLOAD_SHIPPING_DATE_TILL),
                        TANKERLOADS.LOADING_ORDER_POSITION.as(TANKERLOAD_LOADING_ORDER_POSITION),
                        MATERIAL_TECHNICAL_RESOURCES.NAME.as(PRODUCT_NAME),
                        TRANSSHIPMENT_ACT_POSITIONS.DELETED.as(DELETED),
                        TRANSSHIPMENT_ACT_POSITIONS.CUSTOMS_CARGO_DECLARATION.as(CCD_NUMBER),
                        getShipmentStationForTransshipmentAct(dataType, availableMtrClasses.field(CARGO_TYPE))
                                .as(SHIPMENT_POINT),
                        OPERATION_STATIONS.NAME.as(OPERATION_POINT),
                        DESTINATION_STATIONS.NAME.as(DESTINATION_POINT),
                        PREVIOUS_ACTS.NUMBER.as(PREVIOUS_ACT_NUMBER),
                        PREVIOUS_ACTS.DATE.as(PREVIOUS_ACT_DATE),
                        PREVIOUS_ACTS.VEHICLE_NUMBER.as(PREVIOUS_ACT_VEHICLE_NUMBER),
                        TRANSSHIPMENT_ACT_POSITIONS.VALUE.as(NET_MASS_IN_TONS),
                        UOMS.CODE.as(UOM_CODE),
                        additionalVolumes.field(MASS_GROSS).as(GROSS_MASS_IN_TONS),
                        additionalVolumes.field(MASS_GOST).as(NET_MASS_IN_TONS_BY_GOST),
                        additionalVolumes.field(BARREL_VOLUME).as(GROSS_VOLUME_IN_BARRELS),
                        SHIPMENTS.WAYBILL_NUMBER.as(SHIPMENT_DOCUMENT_NUMBER),
                        coalesce(shipmentTankerName.field(TANKER_NAME_ENGLISH), SHIPMENTS.VEHICLE_NUMBER)
                                .as(VEHICLE_ON_SHIPMENT),
                        SHIPMENTS.SHIPMENT_DATE.as(SHIPMENT_DATE),
                        PLAN_BATCHES.ID.as(PLAN_BATCH_NUMBER),
                        PLAN_BATCHES.SHIPPING_PERIOD.as(PLAN_BATCH_DATE),
                        SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER.as(ROUTE_TELEGRAM_NUMBER),
                        SALES_CONTRACTS.QUANTITY_CONVERSION_TABLE.as(CONVERSION_TABLE_NUMBER),
                        getOilDensityAt15Degrees().as(OIL_DENSITY_AT_15_DEGREES),
                        getOilDensityAt20Degrees().as(OIL_DENSITY_AT_20_DEGREES),
                        getWaterMassPercentage().as(WATER_MASS_PERCENTAGE),
                        getSedimentsMassPercentage().as(SEDIMENTS_MASS_PERCENTAGE),
                        getSulfurMassPercentage().as(SULFUR_MASS_PERCENTAGE),
                        getChlorineSaltsMassPercentage().as(CHLORINE_SALTS_MASS_PERCENTAGE),
                        getChlorineSaltsMassConcentration().as(CHLORINE_SALTS_MASS_CONCENTRATION))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACT_TYPES.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID))
                .join(shipmentConditionsRestriction)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID
                            .eq(shipmentConditionsRestriction.field(SHIPMENT_CONDITIONS.ID)))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(TRANSSHIPMENT_ACTS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .outerApply(transshipmentInfo)
                .crossApply(deletionInfo)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .leftJoin(currentRequestStatus)
                    .on(currentRequestStatus.field(ENTITY_ID).eq(TRANSSHIPMENT_ACTS.ID.cast(String.class))
                            .and(currentRequestStatus.field(POSITION_ID).eq(TRANSSHIPMENT_ACT_POSITIONS.ID)))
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
                .leftJoin(COUNTERPARTIES)
                    .on(coalesce(PLAN_BATCHES.PRODUCER_ID, SHIPMENTS.REFINERY_ID).eq(COUNTERPARTIES.ID))
                .leftJoin(PREVIOUS_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(PREVIOUS_ACTS.ID))
                .leftJoin(ROUTE_NODES)
                    .on(positionDeparturePointId.eq(ROUTE_NODES.ID))
                .leftJoin(OPERATION_STATIONS)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(OPERATION_STATIONS.ID))
                .leftJoin(SALES_CONTRACTS)
                    .on(SALES_CONTRACTS.ID.eq(PLAN_BATCHES.SALES_CONTRACT_ID))
                .leftJoin(CONTRACTS)
                    .on(TRANSSHIPMENT_ACTS.SALES_ORDER_ID.eq(CONTRACTS.ID))
                .leftJoin(UOMS)
                    .on(UOMS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID))
                .leftJoin(TANKERLOAD_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID.eq(TANKERLOAD_POSITIONS.ID)
                            .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED))
                .leftJoin(TANKERLOADS).on(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID))
                .outerApply(additionalVolumes)
                .outerApply(tankerName)
                .outerApply(shipmentTankerName)
                .outerApply(additionalDocumentsRequestStatus)
                .where(buildCondition(searchCriteria,
                        inspectorPermissions,
                        availableMtrClasses,
                        defaultStatusValues.field(STATUS),
                        buildShipmentsContractNumberCondition(),
                        currentRequestStatus.field(ACT_INTEGRATION_STATUS),
                        additionalDocumentsTransferStatusField,
                        deletionInfo.field(DELETED),
                        SHIPMENTS.SALES_MARKET,
                        actVolume,
                        coalesce(transshipmentInfo.field(VOLUME_VALUE), BigDecimal.ZERO)));

        return query.fetch(row -> convert(row, cargoTypeConverter, transferStatusConverter));
    }

    /**
     * Данный метод добавлен из-за разницы в фильтрации по полю контракта для печатной формы
     * и для отчета в рм Движение грузов. Возвращаемая функция создает необходимый
     * condition с участием отформатированной для likeIgnoreCase строки pattern.
     */
    private Function<Field<String>, Condition> buildShipmentsContractNumberCondition() {
        return pattern -> exists(selectOne()
                .from(SHIPMENTS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                        .and(SHIPMENTS.CONTRACT_NUMBER.likeIgnoreCase(pattern))
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())));
    }

    private Field<BigDecimal> getOilDensityAt15Degrees() {
        return getRecalculationParamByCode(OilQualityIndicator.DENSITY_15);
    }

    private Field<BigDecimal> getOilDensityAt20Degrees() {
        return getRecalculationParamByCode(OilQualityIndicator.DENSITY_20);
    }

    private Field<BigDecimal> getWaterMassPercentage() {
        return getRecalculationParamByCode(OilQualityIndicator.MASS_FRACTION_WATER);
    }

    private Field<BigDecimal> getSedimentsMassPercentage() {
        return getRecalculationParamByCode(OilQualityIndicator.MASS_FRACTION_SEDIMENTS);
    }

    private Field<BigDecimal> getSulfurMassPercentage() {
        return getRecalculationParamByCode(OilQualityIndicator.MASS_FRACTION_SULFUR);
    }

    private Field<BigDecimal> getChlorineSaltsMassPercentage() {
        return getRecalculationParamByCode(OilQualityIndicator.MASS_FRACTION_CHLORINE_SALTS);
    }

    private Field<BigDecimal> getChlorineSaltsMassConcentration() {
        return getRecalculationParamByCode(OilQualityIndicator.MASS_FRACTION_CHLORINE_SALTS_MG);
    }

    private Field<BigDecimal> getRecalculationParamByCode(OilQualityIndicator code) {
        return select(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.VALUE)
                .from(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS)
                .where(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                        .and(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE.eq(code.name())))
                .asField();
    }

    private Field<Object> getShipmentStationForTransshipmentAct(ReportDataType dataType,
                                                                Field<String> cargoType) {
        if (dataType == ReportDataType.RECEIPT_TRANSSHIPMENT) {
            return when(cargoType.eq(CargoType.OIL_PRODUCT.name()),
                    getShipmentStationForReceiptTransshipmentByOilProduct())
                    .otherwise(getDefaultShipmentStationForTransshipmentAct(PREVIOUS_ACTS));
        }

        return getDefaultShipmentStationForTransshipmentAct(TRANSSHIPMENT_ACTS);
    }

    private Field<Object> getDefaultShipmentStationForTransshipmentAct(TransshipmentActs transshipmentActs) {
        return select(SHIPMENT_STATIONS.NAME)
                .from(SHIPMENT_STATIONS)
                .where(SHIPMENT_STATIONS.ID.eq(transshipmentActs.TRANSSHIPMENT_POINT_ID))
                .limit(1)
                .asField();
    }

    private Field<Object> getShipmentStationForReceiptTransshipmentByOilProduct() {
        var previousActQueryShipmentStation = select(SHIPMENT_STATIONS.NAME)
                .from(SHIPMENT_STATIONS)
                .where(SHIPMENT_STATIONS.ID.eq(PREVIOUS_ACTS.TRANSSHIPMENT_POINT_ID))
                .limit(1)
                .asField();

        var shipmentFromShipment = select(SHIPMENT_STATIONS.NAME)
                .from(SHIPMENT_STATIONS)
                .where(SHIPMENT_STATIONS.ID.eq(SHIPMENTS.DEPARTURE_STATION_ID))
                .limit(1)
                .asField();

        return coalesce(previousActQueryShipmentStation, shipmentFromShipment);
    }

    private CargoMovementPrintedFormPosition convert(Record row,
                                                     CargoTypeConverter cargoTypeConverter,
                                                     TransferStatusConverter transferStatusConverter) {
        return CargoMovementPrintedFormPosition.builder()
                .cargoMovementId(row.get(ID))
                .cargoType(row.get(CARGO_TYPE, cargoTypeConverter))
                .transferStatus(row.get(POSITION_INTEGRATION_STATUS, transferStatusConverter))
                .lastResponseMessageFromLukoil(row.get(POSITION_INTEGRATION_MESSAGE))
                .status(row.get(APPROVAL_STATUS))
                .documentType(row.get(DOCUMENT_TYPE))
                .documentNumber(row.get(DOCUMENT_NUMBER))
                .documentDate(row.get(DOCUMENT_DATE))
                .shipmentCondition(row.get(SHIPMENT_CONDITION))
                .vehicleNumber(row.get(VEHICLE_NUMBER))
                .tankerName(row.get(TANKER_NAME))
                .tankerloadData(buildTankerloadData(row))
                .ccdNumber(row.get(CCD_NUMBER))
                .shipmentPointName(row.get(SHIPMENT_POINT))
                .operationPointName(row.get(OPERATION_POINT))
                .destinationPointName(row.get(DESTINATION_POINT))
                .productName(row.get(PRODUCT_NAME))
                .deleted(row.get(DELETED))
                .previousActNumber(row.get(PREVIOUS_ACT_NUMBER))
                .previousActDate(row.get(PREVIOUS_ACT_DATE))
                .previousActVehicleNumber(row.get(PREVIOUS_ACT_VEHICLE_NUMBER))
                .netMassInTons(row.get(NET_MASS_IN_TONS))
                .uomCode(row.get(UOM_CODE))
                .grossMassInTons(row.get(GROSS_MASS_IN_TONS))
                .netMassInTonsByGost(row.get(NET_MASS_IN_TONS_BY_GOST))
                .grossVolumeInBarrels(row.get(GROSS_VOLUME_IN_BARRELS))
                .shipmentDocumentNumber(row.get(SHIPMENT_DOCUMENT_NUMBER))
                .vehicleOnShipment(row.get(VEHICLE_ON_SHIPMENT))
                .shipmentDate(row.get(SHIPMENT_DATE))
                .planBatchNumber(row.get(PLAN_BATCH_NUMBER))
                .planBatchDate(row.get(PLAN_BATCH_DATE))
                .routeTelegramNumber(row.get(ROUTE_TELEGRAM_NUMBER))
                .conversionTableNumber(row.get(CONVERSION_TABLE_NUMBER))
                .oilDensityAt15Degrees(row.get(OIL_DENSITY_AT_15_DEGREES))
                .oilDensityAt20Degrees(row.get(OIL_DENSITY_AT_20_DEGREES))
                .waterMassPercentage(row.get(WATER_MASS_PERCENTAGE))
                .sedimentsMassPercentage(row.get(SEDIMENTS_MASS_PERCENTAGE))
                .sulfurSaltsMassPercentage(row.get(SULFUR_MASS_PERCENTAGE))
                .chlorineSaltsMassPercentage(row.get(CHLORINE_SALTS_MASS_PERCENTAGE))
                .chlorineSaltsMassConcentration(row.get(CHLORINE_SALTS_MASS_CONCENTRATION))
                .build();
    }

    //TODO: make as common query
    private Select<? extends Record> buildIntegrationRequestStatuses() {
        val positionIntegrationStatuses = select(
                    TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.ENTITY_ID.as(ENTITY_ID),
                    INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION.as(INTEGRATION_VERSION),
                    TRANSSHIPMENT_ACT_POSITIONS.ID.as(POSITION_ID),
                    TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.STATUS.as(POSITION_INTEGRATION_STATUS),
                    TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.MESSAGE.as(POSITION_INTEGRATION_MESSAGE))
                .distinctOn(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.ENTITY_ID,
                        TRANSSHIPMENT_ACT_POSITIONS.ID)
                .from(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES)
                .join(INTEGRATION_REQUESTS).on(INTEGRATION_REQUESTS.ID
                        .eq(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.INTEGRATION_REQUEST_ID))
                .join(INTEGRATION_REQUEST_ENTITIES)
                    .on(INTEGRATION_REQUEST_ENTITIES.INTEGRATION_REQUEST_ID.eq(INTEGRATION_REQUESTS.ID))
                .join(TRANSSHIPMENT_ACT_POSITIONS).on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.cast(String.class)
                        .eq(INTEGRATION_REQUEST_ENTITIES.ENTITY_ID))
                .join(TRANSSHIPMENT_ACT_POSITION_CODES)
                    .on(TRANSSHIPMENT_ACT_POSITION_CODES.POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                            .and(TRANSSHIPMENT_ACT_POSITION_CODES.TYPE.eq(EntityCodeType.OUTBOUND.name()))
                            .and(TRANSSHIPMENT_ACT_POSITION_CODES.VALUE
                                    .eq(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.ANSWERED_ENTITY_ID)
                                    .or(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.ANSWERED_ENTITY_ID.isNull())))
                .where(INTEGRATION_REQUESTS.DATA_FLOW.eq(DataFlow.ACTS.name()))
                .orderBy(TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.ENTITY_ID,
                        TRANSSHIPMENT_ACT_POSITIONS.ID,
                        INTEGRATION_REQUESTS.TIMESTAMP.desc(),
                        TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.TIMESTAMP.desc(),
                        INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION.desc(),
                        TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES.ANSWERED_ENTITY_ID.asc().nullsLast());

        val errors = List.of(ERROR.name(), NOT_VALID_TO_TRANSFER.name(), FAILED_TRANSFER.name(), UNKNOWN.name());
        val sent = List.of(POSTED.name(), SENT.name());
        val success = List.of(SKIPPED_TRANSFER.name(), SUCCESS.name());

        val integrationEntityGroup = name("integration_entity_group")
                .as(partitionBy(positionIntegrationStatuses.field(ENTITY_ID)));

        return select(positionIntegrationStatuses.field(ENTITY_ID).as(ENTITY_ID),
                positionIntegrationStatuses.field(INTEGRATION_VERSION).as(INTEGRATION_VERSION),
                positionIntegrationStatuses.field(POSITION_ID).as(POSITION_ID),
                positionIntegrationStatuses.field(POSITION_INTEGRATION_STATUS).as(POSITION_INTEGRATION_STATUS),
                positionIntegrationStatuses.field(POSITION_INTEGRATION_MESSAGE).as(POSITION_INTEGRATION_MESSAGE),
                when(boolOr(positionIntegrationStatuses.field(POSITION_INTEGRATION_STATUS).in(errors))
                                .over(integrationEntityGroup),
                        inline(TransferStatus.ERROR.name()))
                .when(boolOr(positionIntegrationStatuses.field(POSITION_INTEGRATION_STATUS).in(sent))
                                .over(integrationEntityGroup),
                        inline(TransferStatus.SENT.name()))
                .when(boolOr(positionIntegrationStatuses.field(POSITION_INTEGRATION_STATUS).in(success))
                                .over(integrationEntityGroup),
                        inline(TransferStatus.SUCCESS.name()))
                .as(ACT_INTEGRATION_STATUS))
                .from(positionIntegrationStatuses)
                .window(integrationEntityGroup);
    }

    private TankerloadData buildTankerloadData(Record row) {
        UUID tankerloadId = row.get(TANKERLOAD_ID);

        if (tankerloadId == null) {
            return null;
        }

        return new TankerloadData(tankerloadId,
                row.get(TANKERLOAD_SHIPPING_DATE_SINCE),
                row.get(TANKERLOAD_SHIPPING_DATE_TILL),
                row.get(TANKERLOAD_LOADING_ORDER_POSITION));
    }
}
