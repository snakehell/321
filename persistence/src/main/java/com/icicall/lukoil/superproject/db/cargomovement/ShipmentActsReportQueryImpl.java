package com.icicall.lukoil.superproject.db.cargomovement;

import com.icicall.lukoil.superproject.application.cargomovement.ShipmentActsReportQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.ChildDocumentsReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.RouteTelegramNumberReportDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresources.MaterialTechnicalResourceDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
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
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static com.icicall.lukoil.superproject.db.Routines.getCounterpartyData;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.cargomovement.ChildDocumentsUtils.extractChildDocuments;
import static com.icicall.lukoil.superproject.db.cargomovement.ShipmentsInfoView.RECEIPT_VALUE;
import static com.icicall.lukoil.superproject.db.cargomovement.ShipmentsInfoView.buildCondition;
import static com.icicall.lukoil.superproject.db.cargomovement.ShipmentsInfoView.buildReceiptInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.buildBuyers;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.calculateDrainDeviationPercent;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.buildInspectorPermissionCte;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VEHICLE_NUMBER;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentActsReportQueryImpl implements ShipmentActsReportQuery {
    private static final Field<String> TRANSPORT_EVENT_DATES_TRANSFER_STATUS
            = field("transport_event_dates_transfer_status", String.class);

    Jooq jooq;

    @Override
    public List<CargoMovementReportDto> perform(CargoMovementSearchCriteria searchCriteria) {
        val departurePoint = ROUTE_NODES.as("departure_point");
        val destinationPoint = ROUTE_NODES.as("destination_point");
        val shipmentOrderContracts = CONTRACTS.as("shipment_order_contracts");
        val buyerId = coalesce(shipmentOrderContracts.CUSTOMER_ID, SHIPMENTS.PAYER_ID);
        val buyers = getCounterpartyData(buyerId, SHIPMENTS.SHIPMENT_DATE);
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val inspectorPermissions
                = buildInspectorPermissionCte(searchCriteria.getUserCompanyId(), searchCriteria.getCargoType());
        val childDocumentsDataField = field("child_documents_data", JSONB[].class);
        val receiptInfo = buildReceiptInfo(childDocumentsDataField);
        val cargoTypeConverter = new CargoTypeConverter();
        val transportationTypeConverter = new TransportationTypeConverter();
        val transferStatusConverter = new TransferStatusConverter();
        val tankerName = TankerNamesView.getTankerNameByDate(SHIPMENTS.TANKER_ID, SHIPMENTS.SHIPMENT_DATE);
        val transportEventDatesTransferStatus = buildCurrentRequestStatus(SHIPMENTS.ID.cast(String.class),
                inline(null, LocalDateTime.class),
                SHIPMENT_INTEGRATION_REQUEST_STATUSES,
                DataFlow.TRANSPORT_EVENT_DATES);

        return jooq.create()
                .withRecursive(availableMtrClasses)
                .with(inspectorPermissions)
                .select(SHIPMENTS.ID,
                        SHIPMENTS.TANKER_ID,
                        SHIPMENT_CONDITIONS.ID,
                        SHIPMENT_CONDITIONS.CODE,
                        SHIPMENT_CONDITIONS.NAME,
                        SHIPMENT_CONDITIONS.TRANSPORTATION_TYPE,
                        SHIPMENTS.WAYBILL_NUMBER,
                        SHIPMENTS.CONTRACT_NUMBER,
                        SHIPMENTS.SHIPMENT_DATE,
                        availableMtrClasses.field(CARGO_TYPE),
                        MATERIAL_TECHNICAL_RESOURCES.ID,
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME,
                        SHIPMENTS.WEIGHT,
                        SHIPMENTS.WEIGHT_WITH_IMPURITIES,
                        SHIPMENTS.CCD,
                        SHIPMENTS.ROUTE_TELEGRAM_NUMBER,
                        destinationPoint.ID,
                        destinationPoint.CODE,
                        destinationPoint.NAME,
                        destinationPoint.ENGLISH_NAME,
                        departurePoint.ID,
                        departurePoint.CODE,
                        departurePoint.NAME,
                        departurePoint.ENGLISH_NAME,
                        COUNTERPARTIES.NAME,
                        COUNTERPARTIES.ENGLISH_NAME,
                        receiptInfo.field(RECEIPT_VALUE),
                        childDocumentsDataField,
                        coalesce(tankerName.field(TANKER_NAME_ENGLISH), SHIPMENTS.VEHICLE_NUMBER).as(VEHICLE_NUMBER),
                        SHIPMENTS.DELETED,
                        SHIPMENTS.ARRIVAL_DATE,
                        coalesce(transportEventDatesTransferStatus.field(STATUS),
                                inline(TransferStatus.UNAVAILABLE.name())).as(TRANSPORT_EVENT_DATES_TRANSFER_STATUS),
                        SHIPMENTS.CODE,
                        buyers.NAME,
                        buyers.ENGLISH_NAME)
                .from(SHIPMENTS)
                .join(SHIPMENT_CONDITIONS)
                    .on(SHIPMENTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(SHIPMENTS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .join(departurePoint)
                    .on(SHIPMENTS.DEPARTURE_STATION_ID.eq(departurePoint.ID))
                .join(destinationPoint)
                    .on(SHIPMENTS.DESTINATION_STATION_ID.eq(destinationPoint.ID))
                .join(COUNTERPARTIES)
                    .on(SHIPMENTS.REFINERY_ID.eq(COUNTERPARTIES.ID))
                .leftJoin(shipmentOrderContracts)
                    .on(SHIPMENTS.ORDER_NUMBER_LUKOIL.eq(shipmentOrderContracts.CODE))
                .outerApply(receiptInfo)
                .outerApply(tankerName)
                .outerApply(transportEventDatesTransferStatus)
                .outerApply(buyers)
                .where(buildCondition(searchCriteria,
                        inspectorPermissions,
                        availableMtrClasses,
                        receiptInfo.field(RECEIPT_VALUE)))
                .fetch(r -> {
                    BigDecimal volume = r.get(SHIPMENTS.WEIGHT);
                    BigDecimal shipped = r.get(receiptInfo.field(RECEIPT_VALUE));

                    BigDecimal drainDeviation = null;
                    BigDecimal drainDeviationPercent = null;
                    if (shipped != null) {
                        drainDeviation = volume.subtract(shipped);
                        drainDeviationPercent = calculateDrainDeviationPercent(drainDeviation, volume);
                    }

                    RouteTelegramNumberReportDto routeTelegram = RouteTelegramNumberReportDto.builder()
                            .fullNumber(r.get(SHIPMENTS.ROUTE_TELEGRAM_NUMBER))
                            .build();

                    ChildDocumentsReportDto childDocumentsReport = extractChildDocuments(r, childDocumentsDataField);

                    return CargoMovementReportDto.builder()
                            .id(r.get(SHIPMENTS.ID))
                            .dataType(ReportDataType.SHIPMENT)
                            .shipmentCondition(buildShipmentCondition(r, transportationTypeConverter))
                            .tankerId(r.get(SHIPMENTS.TANKER_ID))
                            .number(r.get(SHIPMENTS.WAYBILL_NUMBER))
                            .date(r.get(SHIPMENTS.SHIPMENT_DATE))
                            .arrivalDate(r.get(SHIPMENTS.ARRIVAL_DATE))
                            .cargoType(r.get(availableMtrClasses.field(CARGO_TYPE), cargoTypeConverter))
                            .materialTechnicalResource(buildMaterialTechnicalResource(r))
                            .operation(Operation.DISPATCH)
                            .volume(volume)
                            .grossVolume(r.get(SHIPMENTS.WEIGHT_WITH_IMPURITIES))
                            .vehicleNumber(r.get(VEHICLE_NUMBER))
                            .operationPoint(buildRouteNode(r, departurePoint))
                            .shipmentPoints(List.of(buildRouteNode(r, departurePoint)))
                            .destinationPoint(buildRouteNode(r, destinationPoint))
                            .manufacturers(List.of(buildManufacturer(r)))
                            .customsCargoDeclaration(r.get(SHIPMENTS.CCD))
                            .routeTelegramNumbers(routeTelegram)
                            .childDocumentsReport(childDocumentsReport)
                            .drainDeviation(drainDeviation)
                            .drainDeviationPercent(drainDeviationPercent)
                            .contractNumber(r.get(SHIPMENTS.CONTRACT_NUMBER))
                            .deleted(r.get(SHIPMENTS.DELETED))
                            .transportEventDatesStatus(
                                    r.get(TRANSPORT_EVENT_DATES_TRANSFER_STATUS, transferStatusConverter))
                            .externalCode(r.get(SHIPMENTS.CODE))
                            .buyers(buildBuyers(r, buyers))
                            .build();
                });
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

    private RouteNodeDto buildRouteNode(Record record, RouteNodes routeNodes) {
        return RouteNodeDto.builder()
                .id(record.get(routeNodes.ID))
                .code(record.get(routeNodes.CODE))
                .name(record.get(routeNodes.NAME))
                .englishName(record.get(routeNodes.ENGLISH_NAME))
                .build();
    }

    private MaterialTechnicalResourceDto buildMaterialTechnicalResource(Record record) {
        return MaterialTechnicalResourceDto.builder()
                .id(record.get(MATERIAL_TECHNICAL_RESOURCES.ID))
                .name(record.get(MATERIAL_TECHNICAL_RESOURCES.NAME))
                .englishName(record.get(MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME))
                .build();
    }

    private CounterpartyDto buildManufacturer(Record record) {
        return CounterpartyDto.builder()
                .name(record.get(COUNTERPARTIES.NAME))
                .englishName(record.get(COUNTERPARTIES.ENGLISH_NAME))
                .build();
    }
}
