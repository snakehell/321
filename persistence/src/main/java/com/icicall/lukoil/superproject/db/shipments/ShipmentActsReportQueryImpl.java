package com.icicall.lukoil.superproject.db.shipments;

import com.icicall.lukoil.superproject.application.shipments.ShipmentActsReportQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.ChildDocumentsReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.RouteTelegramNumberReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ShipmentStatus;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.db.Constants;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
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
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CHILD_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MAX_CHILD_DOCUMENT_DATE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MIN_CHILD_DOCUMENT_DATE;
import static com.icicall.lukoil.superproject.db.views.ProducerRestrictionsConditionBuilder.permittedProducersCondition;
import static org.jooq.impl.DSL.concat;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.groupConcatDistinct;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.lower;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.min;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentActsReportQueryImpl implements ShipmentActsReportQuery {
    private static final Field<BigDecimal> RECEIPT_VALUE = field("receipt_value", BigDecimal.class);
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

        return jooq.create()
                .withRecursive(availableMtrClasses)
                .select(SHIPMENTS.ID,
                        SHIPMENT_CONDITIONS.ID,
                        SHIPMENT_CONDITIONS.CODE,
                        SHIPMENT_CONDITIONS.NAME,
                        SHIPMENT_CONDITIONS.TRANSPORTATION_TYPE,
                        TANKERS.ID,
                        SHIPMENTS.WAYBILL_NUMBER,
                        SHIPMENTS.SHIPMENT_DATE,
                        availableMtrClasses.field(CARGO_TYPE),
                        MATERIAL_TECHNICAL_RESOURCES.ID,
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        SHIPMENTS.WEIGHT,
                        SHIPMENTS.VEHICLE_NUMBER,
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
                        receiptInfo.field(MAX_CHILD_DOCUMENT_DATE))
                .from(SHIPMENTS)
                .join(SHIPMENT_CONDITIONS).on(SHIPMENTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .leftJoin(TANKERS).on(SHIPMENTS.TANKER_ID.eq(TANKERS.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES).on(SHIPMENTS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .join(departurePoint).on(SHIPMENTS.DEPARTURE_STATION_ID.eq(departurePoint.ID))
                .join(destinationPoint).on(SHIPMENTS.DESTINATION_STATION_ID.eq(destinationPoint.ID))
                .join(COUNTERPARTIES).on(SHIPMENTS.REFINERY_ID.eq(COUNTERPARTIES.ID))
                .leftJoin(receiptInfo)
                .on(receiptInfo.field(SHIPMENT_ID).eq(SHIPMENTS.ID))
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
                            .tankerId(r.get(TANKERS.ID))
                            .number(r.get(SHIPMENTS.WAYBILL_NUMBER))
                            .date(r.get(SHIPMENTS.SHIPMENT_DATE))
                            .cargoType(r.get(availableMtrClasses.field(CARGO_TYPE), cargoTypeConverter))
                            .mtrId(r.get(MATERIAL_TECHNICAL_RESOURCES.ID))
                            .mtrName(r.get(MATERIAL_TECHNICAL_RESOURCES.NAME))
                            .operation(Operation.DISPATCH)
                            .volume(volume)
                            .vehicleNumber(r.get(SHIPMENTS.VEHICLE_NUMBER))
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

    private Condition buildCondition(CargoMovementSearchCriteria searchCriteria,
                                     Table<? extends Record> availableMtrClasses) {
        val moveCategoriesForSkip = List.of(Constants.MoveCategories.RESPONSIBLE_STORAGE,
                Constants.MoveCategories.FOR_OWN_NEEDS,
                Constants.MoveCategories.FOR_FURTHER_TRANSPORTATION);

        Condition condition = SHIPMENTS.MOVE_CATEGORY.notIn(moveCategoriesForSkip)
                .or(SHIPMENTS.MOVE_CATEGORY.isNull());

        condition = condition.and(permittedProducersCondition(searchCriteria.getUsername(), SHIPMENTS.REFINERY_ID));

        if (searchCriteria.getCargoType() != null) {
            condition =
                    condition.and(availableMtrClasses.field(CARGO_TYPE).eq(searchCriteria.getCargoType().name()));
        }

        if (searchCriteria.getMtrNode() != null) {
            condition = condition.and(SHIPMENTS.MATERIAL_ID.eq(searchCriteria.getMtrNode().getId()));
        }

        if (searchCriteria.getManufacturer() != null) {
            condition = condition.and(SHIPMENTS.REFINERY_ID.eq(searchCriteria.getManufacturer().getId()));
        }

        if (searchCriteria.getShipmentCondition() != null) {
            condition =
                    condition.and(SHIPMENTS.SHIPMENT_CONDITION_ID.eq(searchCriteria.getShipmentCondition().getId()));
        }

        if (searchCriteria.getSalesMarket() != null) {
            condition = condition.and(SHIPMENTS.SALES_MARKET.eq(searchCriteria.getSalesMarket().name()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getRouteTelegrams())) {
            val routeTelegramsFilter = searchCriteria.getRouteTelegrams();

            if (routeTelegramsFilter.size() == 1) {
                val routeTelegramTemplate = QueryUtils.getPatternToLikeCondition(routeTelegramsFilter.get(0).trim());
                condition = condition.and(SHIPMENTS.ROUTE_TELEGRAM_NUMBER.likeIgnoreCase(routeTelegramTemplate));
            } else {
                val routeTelegrams = routeTelegramsFilter.stream()
                        .map(s -> s.trim().toLowerCase())
                        .distinct()
                        .collect(Collectors.toList());
                condition = condition.and(lower(SHIPMENTS.ROUTE_TELEGRAM_NUMBER).in(routeTelegrams));
            }
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getVehicleNumbers())) {
            val vehicleNumbers = searchCriteria.getVehicleNumbers()
                    .stream()
                    .map(s -> s.trim().toLowerCase())
                    .distinct()
                    .collect(Collectors.toList());

            condition = condition.and(lower(SHIPMENTS.VEHICLE_NUMBER).in(vehicleNumbers));
        }

        if (searchCriteria.getSinceDate() != null) {
            condition = condition.and(SHIPMENTS.SHIPMENT_DATE.ge(searchCriteria.getSinceDate()));
        }

        if (searchCriteria.getTillDate() != null) {
            condition = condition.and(SHIPMENTS.SHIPMENT_DATE.le(searchCriteria.getTillDate()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getDocumentNumbers())) {
            val documentNumbersFilter = searchCriteria.getDocumentNumbers();

            if (documentNumbersFilter.size() == 1) {
                val documentNumberTemplate = QueryUtils.getPatternToLikeCondition(documentNumbersFilter.get(0).trim());
                condition = condition.and(SHIPMENTS.WAYBILL_NUMBER.likeIgnoreCase(documentNumberTemplate));
            } else {
                val documentNumbers = documentNumbersFilter.stream()
                        .map(s -> s.trim().toLowerCase())
                        .distinct()
                        .collect(Collectors.toList());
                condition = condition.and(lower(SHIPMENTS.WAYBILL_NUMBER).in(documentNumbers));
            }
        }

        if (StringUtils.hasText(searchCriteria.getCustomsCargoDeclaration())) {
            val customsCargoDeclarationTemplate =
                    QueryUtils.getPatternToLikeCondition(searchCriteria.getCustomsCargoDeclaration().trim());
            condition = condition.and(SHIPMENTS.CCD.likeIgnoreCase(customsCargoDeclarationTemplate));
        }

        if (searchCriteria.getDeparturePoint() != null) {
            condition = condition.and(SHIPMENTS.DEPARTURE_STATION_ID.eq(searchCriteria.getDeparturePoint().getId()));
        }

        if (searchCriteria.getDestinationPoint() != null) {
            condition =
                    condition.and(SHIPMENTS.DESTINATION_STATION_ID.eq(searchCriteria.getDestinationPoint().getId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getShipmentStatuses())
                && searchCriteria.getShipmentStatuses().size() == 1) {
            condition = condition.and(buildShipmentStatusesCondition(searchCriteria));
        }

        return condition;
    }

    private Condition buildShipmentStatusesCondition(CargoMovementSearchCriteria searchCriteria) {
        List<ShipmentStatus> shipmentStatuses = searchCriteria.getShipmentStatuses();

        if (shipmentStatuses.contains(ShipmentStatus.ACCEPTED)) {
            return RECEIPT_VALUE.isNotNull();
        } else if (shipmentStatuses.contains(ShipmentStatus.ON_THE_WAY)) {
            return RECEIPT_VALUE.isNull();
        }

        return noCondition();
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
