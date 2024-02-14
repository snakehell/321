package com.icicall.lukoil.superproject.db.cargomovement;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.ShipmentStatus;
import com.icicall.lukoil.superproject.db.Constants;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.ProducerRestrictionsConditionBuilder.permittedProducersCondition;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.lower;
import static org.jooq.impl.DSL.noCondition;

class ShipmentsInfoView {
    protected static final Field<BigDecimal> RECEIPT_VALUE = field("receipt_value", BigDecimal.class);

    protected static Condition buildCondition(CargoMovementSearchCriteria searchCriteria,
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

    private static Condition buildShipmentStatusesCondition(CargoMovementSearchCriteria searchCriteria) {
        List<ShipmentStatus> shipmentStatuses = searchCriteria.getShipmentStatuses();

        if (shipmentStatuses.contains(ShipmentStatus.ACCEPTED)) {
            return RECEIPT_VALUE.isNotNull();
        } else if (shipmentStatuses.contains(ShipmentStatus.ON_THE_WAY)) {
            return RECEIPT_VALUE.isNull();
        }

        return noCondition();
    }
}
