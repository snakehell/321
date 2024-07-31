package com.icicall.lukoil.superproject.db.cargomovement;

import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.ShipmentStatus;
import com.icicall.lukoil.superproject.db.Constants;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.cargomovement.ChildDocumentsUtils.buildChildDocumentsDataField;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionCondition.buildExistsShipmentInspectorPermissionCondition;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodeCondition;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.lower;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

class ShipmentsInfoView {
    protected static final Field<BigDecimal> RECEIPT_VALUE = field("receipt_value", BigDecimal.class);
    protected static final Field<UUID> SHIPMENT_ID = field("SHIPMENT_ID", UUID.class);

    protected static Table<? extends Record> buildReceiptInfo() {
        return buildReceiptInfo(false);
    }

    protected static Table<? extends Record> buildReceiptInfo(boolean withActsInfo) {
        val convertedPositionAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);

        Collection<Field<?>> fields = new ArrayList<>();
        fields.add(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.as(SHIPMENT_ID));
        fields.add(sum(convertedPositionAmount).as(RECEIPT_VALUE));

        Table<Record> nextActsInfo = TRANSSHIPMENT_ACT_POSITIONS
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID))
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID));

        if (withActsInfo) {
            val tankerName = TankerNamesView.getTankerNameByDate(TRANSSHIPMENT_ACTS.TANKER_ID, TRANSSHIPMENT_ACTS.DATE);
            fields.add(buildChildDocumentsDataField(TRANSSHIPMENT_ACTS, tankerName));
            nextActsInfo = nextActsInfo.outerApply(tankerName);
        }

        return select(fields)
                .from(nextActsInfo)
                .where(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.isNull()
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name())
                                .or(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name())
                                        .and(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_FROM_SHIPMENT.isTrue()))))
                .groupBy(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID)
                .asTable("receipt_info");
    }

    protected static Field<BigDecimal> getReceiptValue(Table<? extends Record> receiptInfo) {
        return coalesce(receiptInfo.field(RECEIPT_VALUE), BigDecimal.ZERO);
    }

    private static Function<Field<String>, Condition> buildContractCondition() {
        return SHIPMENTS.CONTRACT_NUMBER::equalIgnoreCase;
    }

    private static Function<Field<UUID>, Condition> buildProducerCondition() {
        return SHIPMENTS.REFINERY_ID::eq;
    }

    protected static Condition buildCondition(CargoMovementSearchCriteria searchCriteria,
                                              Table<? extends Record> inspectorPermissions,
                                              Table<? extends Record> availableMtrClasses,
                                              Field<BigDecimal> receiptValue) {
        val moveCategoriesForSkip = List.of(Constants.MoveCategories.RESPONSIBLE_STORAGE,
                Constants.MoveCategories.FOR_OWN_NEEDS,
                Constants.MoveCategories.FOR_FURTHER_TRANSPORTATION);

        val producerRestriction = buildUserRestrictionCondition(
                searchCriteria.getUsername(),
                SHIPMENTS.REFINERY_ID,
                UUID.class,
                UserRestrictionType.PRODUCER);

        Condition condition = SHIPMENTS.MOVE_CATEGORY.notIn(moveCategoriesForSkip)
                .or(SHIPMENTS.MOVE_CATEGORY.isNull());

        condition = condition.and(producerRestriction);

        condition = condition.and(permittedRouteNodeCondition(searchCriteria.getUsername(),
                SHIPMENTS.DEPARTURE_STATION_ID, SHIPMENTS.DESTINATION_STATION_ID));

        if (searchCriteria.getUserCompanyId() != null) {
            condition = condition.and(buildExistsShipmentInspectorPermissionCondition(
                    inspectorPermissions,
                    searchCriteria.getCargoType(),
                    SHIPMENTS.ID,
                    SHIPMENTS.DESTINATION_STATION_ID,
                    MATERIAL_TECHNICAL_RESOURCES.ID,
                    buildProducerCondition(),
                    buildContractCondition()));
        }

        if (searchCriteria.getCargoType() != null) {
            condition =
                    condition.and(availableMtrClasses.field(CARGO_TYPE).eq(searchCriteria.getCargoType().name()));
        }

        if (searchCriteria.getCargoType() == CargoType.OIL_PRODUCT) {
            val mtrRestriction = buildUserRestrictionCondition(
                    searchCriteria.getUsername(),
                    MATERIAL_TECHNICAL_RESOURCES.ID,
                    UUID.class,
                    UserRestrictionType.PRODUCT);

            condition = condition.and(mtrRestriction);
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

        if (searchCriteria.getOperationPoint() != null) {
            condition = condition.and(SHIPMENTS.DEPARTURE_STATION_ID.eq(searchCriteria.getOperationPoint().getId()));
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

        if (searchCriteria.getWithDeviations() != null) {
            condition = condition.and(searchCriteria.getWithDeviations()
                    ? SHIPMENTS.WEIGHT.ne(receiptValue)
                    : SHIPMENTS.WEIGHT.eq(receiptValue));
        }

        if (searchCriteria.getContractNumberTemplate() != null) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getContractNumberTemplate());
            condition = condition.and(SHIPMENTS.CONTRACT_NUMBER.likeIgnoreCase(pattern));
        }

        if (searchCriteria.getTanker() != null) {
            condition = condition.and(SHIPMENTS.TANKER_ID.eq(searchCriteria.getTanker().getId()));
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
