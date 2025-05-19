package com.icicall.lukoil.superproject.db.cargomovement;

import com.icicall.lukoil.superproject.application.cargomovement.ShipmentActsReportQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.ChildDocumentsReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.RouteTelegramNumberReportDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import com.icicall.lukoil.superproject.db.converters.TransportationTypeConverter;
import com.icicall.lukoil.superproject.db.tables.RouteNodes;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.JSONB;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.cargomovement.ChildDocumentsUtils.extractChildDocuments;
import static com.icicall.lukoil.superproject.db.cargomovement.ShipmentsInfoView.RECEIPT_VALUE;
import static com.icicall.lukoil.superproject.db.cargomovement.ShipmentsInfoView.buildCondition;
import static com.icicall.lukoil.superproject.db.cargomovement.ShipmentsInfoView.buildReceiptInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.ShipmentsInfoView.getReceiptValue;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.calculateDrainDeviationPercent;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionView.buildInspectorPermissionCte;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VEHICLE_NUMBER;
import static com.icicall.lukoil.superproject.db.views.ShipmentRestrictionView.buildShipmentRestriction;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.field;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentActsReportQueryImpl implements ShipmentActsReportQuery {
    Jooq jooq;

    @Override
    public List<CargoMovementReportDto> perform(CargoMovementSearchCriteria searchCriteria) {
        val departurePoint = ROUTE_NODES.as("departure_point");
        val destinationPoint = ROUTE_NODES.as("destination_point");
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val inspectorPermissions
                = buildInspectorPermissionCte(searchCriteria.getUserCompanyId(), searchCriteria.getCargoType());
        val childDocumentsDataField = field("child_documents_data", JSONB[].class);
        val receiptInfo = buildReceiptInfo(childDocumentsDataField);
        val cargoTypeConverter = new CargoTypeConverter();
        val transportationTypeConverter = new TransportationTypeConverter();
        val tankerName = TankerNamesView.getTankerNameByDate(SHIPMENTS.TANKER_ID, SHIPMENTS.SHIPMENT_DATE);
        val receiptValue = getReceiptValue(receiptInfo);
        val shipmentConditionsRestriction = buildShipmentRestriction(searchCriteria.getUsername());

        return jooq.create()
                .withRecursive(availableMtrClasses)
                .with(inspectorPermissions)
                .select(SHIPMENTS.ID,
                        SHIPMENTS.TANKER_ID,
                        shipmentConditionsRestriction.field(SHIPMENT_CONDITIONS.ID),
                        shipmentConditionsRestriction.field(SHIPMENT_CONDITIONS.CODE),
                        shipmentConditionsRestriction.field(SHIPMENT_CONDITIONS.NAME),
                        shipmentConditionsRestriction.field(SHIPMENT_CONDITIONS.TRANSPORTATION_TYPE),
                        SHIPMENTS.WAYBILL_NUMBER,
                        SHIPMENTS.CONTRACT_NUMBER,
                        SHIPMENTS.SHIPMENT_DATE,
                        availableMtrClasses.field(CARGO_TYPE),
                        MATERIAL_TECHNICAL_RESOURCES.ID,
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        SHIPMENTS.WEIGHT,
                        SHIPMENTS.WEIGHT_WITH_IMPURITIES,
                        SHIPMENTS.CCD,
                        SHIPMENTS.ROUTE_TELEGRAM_NUMBER,
                        destinationPoint.ID,
                        destinationPoint.CODE,
                        destinationPoint.NAME,
                        departurePoint.ID,
                        departurePoint.CODE,
                        departurePoint.NAME,
                        COUNTERPARTIES.NAME,
                        receiptValue.as(RECEIPT_VALUE),
                        childDocumentsDataField,
                        coalesce(tankerName.field(TANKER_NAME_ENGLISH), SHIPMENTS.VEHICLE_NUMBER).as(VEHICLE_NUMBER),
                        SHIPMENTS.DELETED,
                        SHIPMENTS.ARRIVAL_DATE)
                .from(SHIPMENTS)
                .join(shipmentConditionsRestriction)
                    .on(SHIPMENTS.SHIPMENT_CONDITION_ID.eq(shipmentConditionsRestriction.field(SHIPMENT_CONDITIONS.ID)))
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
                .outerApply(receiptInfo)
                .outerApply(tankerName)
                .where(buildCondition(searchCriteria,
                        inspectorPermissions,
                        availableMtrClasses,
                        receiptValue))
                .fetch(r -> {
                    BigDecimal volume = r.get(SHIPMENTS.WEIGHT);
                    BigDecimal drainDeviation = volume.subtract(r.get(RECEIPT_VALUE));
                    BigDecimal drainDeviationPercent = calculateDrainDeviationPercent(drainDeviation, volume);

                    RouteTelegramNumberReportDto routeTelegram = RouteTelegramNumberReportDto.builder()
                            .fullNumber(r.get(SHIPMENTS.ROUTE_TELEGRAM_NUMBER))
                            .build();

                    ChildDocumentsReportDto childDocumentsReport = extractChildDocuments(r, childDocumentsDataField);

                    return CargoMovementReportDto.builder()
                            .id(r.get(SHIPMENTS.ID))
                            .dataType(ReportDataType.SHIPMENT)
                            .shipmentCondition(buildShipmentCondition(r,
                                    transportationTypeConverter, shipmentConditionsRestriction))
                            .tankerId(r.get(SHIPMENTS.TANKER_ID))
                            .number(r.get(SHIPMENTS.WAYBILL_NUMBER))
                            .date(r.get(SHIPMENTS.SHIPMENT_DATE))
                            .arrivalDate(r.get(SHIPMENTS.ARRIVAL_DATE))
                            .cargoType(r.get(availableMtrClasses.field(CARGO_TYPE), cargoTypeConverter))
                            .mtrId(r.get(MATERIAL_TECHNICAL_RESOURCES.ID))
                            .mtrName(r.get(MATERIAL_TECHNICAL_RESOURCES.NAME))
                            .operation(Operation.DISPATCH)
                            .volume(volume)
                            .grossVolume(r.get(SHIPMENTS.WEIGHT_WITH_IMPURITIES))
                            .vehicleNumber(r.get(VEHICLE_NUMBER))
                            .operationPoint(buildRouteNode(r, departurePoint))
                            .shipmentPoint(buildRouteNode(r, departurePoint))
                            .destinationPoint(buildRouteNode(r, destinationPoint))
                            .manufacturerName(r.get(COUNTERPARTIES.NAME))
                            .customsCargoDeclaration(r.get(SHIPMENTS.CCD))
                            .routeTelegramNumbers(routeTelegram)
                            .childDocumentsReport(childDocumentsReport)
                            .drainDeviation(drainDeviation)
                            .drainDeviationPercent(drainDeviationPercent)
                            .contractNumber(r.get(SHIPMENTS.CONTRACT_NUMBER))
                            .deleted(r.get(SHIPMENTS.DELETED))
                            .build();
                });
    }

    private ShipmentConditionDto buildShipmentCondition(Record record,
                                                        TransportationTypeConverter converter,
                                                        Select<? extends Record> shipmentConditionsRestriction) {
        return ShipmentConditionDto.builder()
                .id(record.get(shipmentConditionsRestriction.field(SHIPMENT_CONDITIONS.ID)))
                .code(record.get(shipmentConditionsRestriction.field(SHIPMENT_CONDITIONS.CODE)))
                .name(record.get(shipmentConditionsRestriction.field(SHIPMENT_CONDITIONS.NAME)))
                .transportationType(record
                        .get(shipmentConditionsRestriction.field(SHIPMENT_CONDITIONS.TRANSPORTATION_TYPE), converter))
                .build();
    }

    private RouteNodeDto buildRouteNode(Record record, RouteNodes routeNodes) {
        return RouteNodeDto.builder()
                .id(record.get(routeNodes.ID))
                .code(record.get(routeNodes.CODE))
                .name(record.get(routeNodes.NAME))
                .build();
    }
}
