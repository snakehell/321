package com.icicall.lukoil.superproject.db.cargomovement;

import com.icicall.lukoil.superproject.application.cargomovement.ShipmentActsReportQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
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
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.cargomovement.ShipmentsInfoView.RECEIPT_VALUE;
import static com.icicall.lukoil.superproject.db.cargomovement.ShipmentsInfoView.buildCondition;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsInfoView.VEHICLE_NUMBER;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CHILD_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MAX_CHILD_DOCUMENT_DATE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MIN_CHILD_DOCUMENT_DATE;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.concat;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.groupConcatDistinct;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.min;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentActsReportQueryImpl implements ShipmentActsReportQuery {
    private static final Field<UUID> SHIPMENT_ID = field("SHIPMENT_ID", UUID.class);

    Jooq jooq;

    @Override
    public List<CargoMovementReportDto> perform(CargoMovementSearchCriteria searchCriteria) {
        val departurePoint = ROUTE_NODES.as("departure_point");
        val destinationPoint = ROUTE_NODES.as("destination_point");
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val receiptInfo = buildReceiptInfo();
        val cargoTypeConverter = new CargoTypeConverter();
        val transportationTypeConverter = new TransportationTypeConverter();
        val tankerName = TankerNamesView.getTankerNameByDate(SHIPMENTS.TANKER_ID, SHIPMENTS.SHIPMENT_DATE);

        return jooq.create()
                .withRecursive(availableMtrClasses)
                .select(SHIPMENTS.ID,
                        SHIPMENTS.TANKER_ID,
                        SHIPMENT_CONDITIONS.ID,
                        SHIPMENT_CONDITIONS.CODE,
                        SHIPMENT_CONDITIONS.NAME,
                        SHIPMENT_CONDITIONS.TRANSPORTATION_TYPE,
                        SHIPMENTS.WAYBILL_NUMBER,
                        SHIPMENTS.SHIPMENT_DATE,
                        availableMtrClasses.field(CARGO_TYPE),
                        MATERIAL_TECHNICAL_RESOURCES.ID,
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        SHIPMENTS.WEIGHT,
                        SHIPMENTS.CCD,
                        SHIPMENTS.ROUTE_TELEGRAM_NUMBER,
                        destinationPoint.ID,
                        destinationPoint.CODE,
                        destinationPoint.NAME,
                        departurePoint.ID,
                        departurePoint.CODE,
                        departurePoint.NAME,
                        COUNTERPARTIES.NAME,
                        receiptInfo.field(RECEIPT_VALUE).as(RECEIPT_VALUE),
                        receiptInfo.field(CHILD_DOCUMENTS),
                        receiptInfo.field(MIN_CHILD_DOCUMENT_DATE),
                        receiptInfo.field(MAX_CHILD_DOCUMENT_DATE),
                        coalesce(tankerName.field(TANKER_NAME_ENGLISH), SHIPMENTS.VEHICLE_NUMBER).as(VEHICLE_NUMBER))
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
                .leftJoin(receiptInfo)
                    .on(receiptInfo.field(SHIPMENT_ID).eq(SHIPMENTS.ID))
                .outerApply(tankerName)
                .where(buildCondition(searchCriteria, availableMtrClasses))
                .fetch(r -> {
                    BigDecimal volume = r.get(SHIPMENTS.WEIGHT);
                    BigDecimal shippedVolume = Optional.ofNullable(r.get(receiptInfo.field(RECEIPT_VALUE)))
                            .orElse(BigDecimal.ZERO);
                    BigDecimal remains = volume.subtract(shippedVolume);

                    RouteTelegramNumberReportDto routeTelegram = RouteTelegramNumberReportDto.builder()
                            .fullNumber(r.get(SHIPMENTS.ROUTE_TELEGRAM_NUMBER))
                            .build();

                    ChildDocumentsReportDto childDocuments = ChildDocumentsReportDto.builder()
                            .documentsInfo(r.get(receiptInfo.field(CHILD_DOCUMENTS)))
                            .minDocumentDate(r.get(receiptInfo.field(MIN_CHILD_DOCUMENT_DATE)))
                            .maxDocumentDate(r.get(receiptInfo.field(MAX_CHILD_DOCUMENT_DATE)))
                            .build();

                    return CargoMovementReportDto.builder()
                            .id(r.get(SHIPMENTS.ID))
                            .dataType(ReportDataType.SHIPMENT)
                            .shipmentCondition(buildShipmentCondition(r, transportationTypeConverter))
                            .tankerId(r.get(SHIPMENTS.TANKER_ID))
                            .number(r.get(SHIPMENTS.WAYBILL_NUMBER))
                            .date(r.get(SHIPMENTS.SHIPMENT_DATE))
                            .cargoType(r.get(availableMtrClasses.field(CARGO_TYPE), cargoTypeConverter))
                            .mtrId(r.get(MATERIAL_TECHNICAL_RESOURCES.ID))
                            .mtrName(r.get(MATERIAL_TECHNICAL_RESOURCES.NAME))
                            .operation(Operation.DISPATCH)
                            .volume(volume)
                            .vehicleNumber(r.get(VEHICLE_NUMBER))
                            .operationPoint(buildRouteNode(r, destinationPoint))
                            .shipmentPoint(buildRouteNode(r, departurePoint))
                            .destinationPoint(buildRouteNode(r, destinationPoint))
                            .manufacturerName(r.get(COUNTERPARTIES.NAME))
                            .customsCargoDeclaration(r.get(SHIPMENTS.CCD))
                            .routeTelegramNumbers(routeTelegram)
                            .childDocuments(childDocuments)
                            .remains(remains)
                            .build();
                });
    }

    private Table<? extends Record> buildReceiptInfo() {
        val convertedPositionAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);

        return select(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.as(SHIPMENT_ID),
                sum(convertedPositionAmount).as(RECEIPT_VALUE),
                groupConcatDistinct(concat(
                        TRANSSHIPMENT_ACTS.NUMBER,
                        inline(" от "),
                        field("to_char({0}, 'DD.MM.YYYY')", TRANSSHIPMENT_ACTS.DATE)))
                        .separator("; ").as(CHILD_DOCUMENTS),
                min(TRANSSHIPMENT_ACTS.DATE).as(MIN_CHILD_DOCUMENT_DATE),
                max(TRANSSHIPMENT_ACTS.DATE).as(MAX_CHILD_DOCUMENT_DATE))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID))
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.isNull()
                    .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                    .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name())
                            .or(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name())
                                    .and(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_FROM_SHIPMENT.isTrue()))))
                .groupBy(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID)
                .asTable("receipt_info");
    }

    private ShipmentConditionDto buildShipmentCondition(Record record, TransportationTypeConverter converter) {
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
                .build();
    }
}
