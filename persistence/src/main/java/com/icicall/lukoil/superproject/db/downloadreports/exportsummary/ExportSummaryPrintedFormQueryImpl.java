package com.icicall.lukoil.superproject.db.downloadreports.exportsummary;

import com.icicall.lukoil.superproject.application.downloadreports.exportsummary.ExportSummaryPrintedFormQuery;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.downloadreports.exportsummary.ExportSummaryPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.exportsummary.ExportSummarySearchCriteria;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import com.icicall.lukoil.superproject.db.tables.RouteNodes;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActs;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.DatePart;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToDate;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.tables.InventoryPositions.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.LOADING_DATE;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.getTankerloadDateForTankerName;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.ProducerSalesPlaceRestrictionConditionBuilder.buildProducerSalesPlaceRestriction;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodeCondition;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.min;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.trunc;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExportSummaryPrintedFormQueryImpl implements ExportSummaryPrintedFormQuery {

    private static final Field<BigDecimal> MASS_FACT = field("mass_fact", BigDecimal.class);
    private static final Field<String> ARRIVAL_PORT = field("arrival_port", String.class);
    private static final Field<String> DEPARTURE_PORT = field("departure_port", String.class);
    private static final Field<Integer> TANKER_IMO = field("tanker_imo", Integer.class);
    private static final RouteNodes BILL_OF_LADING_ROUTE_NODES = ROUTE_NODES.as("consignment_route_nodes");
    private static final RouteNodes TANKERLOAD_ROUTE_NODES = ROUTE_NODES.as("tankerload_route_nodes");
    private static final TransshipmentActs PREVIOUS_ACTS = TRANSSHIPMENT_ACTS.as("previous_acts");

    Jooq jooq;

    @Override
    public List<ExportSummaryPrintedForm.ExportDeal> perform(@NonNull ExportSummarySearchCriteria searchCriteria) {
        val cargoTypeConverter = new CargoTypeConverter();
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val tankerName = TankerNamesView.getTankerNameByDate(TANKERS.ID, getTankerloadDateForTankerName(TANKERLOADS));

        val convertedPositionAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);

        val query = jooq.create()
                .withRecursive(availableMtrClasses)
                .select(TANKERLOADS.CARGO_TYPE,
                        sum(convertedPositionAmount).as(MASS_FACT),
                        tankerName.field(TANKER_NAME_ENGLISH).as(TANKER_NAME_ENGLISH),
                        TANKERS.IMO.as(TANKER_IMO),
                        TANKERS.FLAG,
                        TANKERLOAD_ROUTE_NODES.NAME.as(DEPARTURE_PORT),
                        when(TANKERLOADS.CARGO_TYPE.eq(CargoType.OIL.name()), UNLOAD_POINTS.DESTINATION)
                                .when(TANKERLOADS.CARGO_TYPE.eq(CargoType.OIL_PRODUCT.name()),
                                        BILL_OF_LADING_ROUTE_NODES.NAME).as(ARRIVAL_PORT),
                        min(TRANSSHIPMENT_ACTS.DATE).as(LOADING_DATE))
                .from(TANKERLOADS)
                .join(TANKERLOAD_ROUTE_NODES)
                    .on(TANKERLOADS.DEPARTURE_POINT_ID.eq(TANKERLOAD_ROUTE_NODES.ID))
                .join(TANKERLOAD_POSITIONS)
                    .on(TANKERLOADS.ID.eq(TANKERLOAD_POSITIONS.TANKERLOAD_ID))
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TANKERLOAD_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID))
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(MATERIAL_TECHNICAL_RESOURCES.ID.eq(TRANSSHIPMENT_ACTS.MATERIAL_ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACT_TYPES.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID))
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID))
                .leftJoin(TANKERS)
                    .on(TANKERLOADS.TANKER_ID.eq(TANKERS.ID))
                .leftJoin(UNLOAD_POINTS)
                    .on(TANKERLOADS.UNLOAD_POINT_ID.eq(UNLOAD_POINTS.ID))
                .leftJoin(SHIPMENTS)
                    .on(SHIPMENTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID))
                .leftJoin(PLAN_BATCHES)
                    .on(PLAN_BATCHES.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID))
                .leftJoin(BILL_OF_LADING_ROUTE_NODES)
                    .on(TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID.eq(BILL_OF_LADING_ROUTE_NODES.ID))
                .leftJoin(PREVIOUS_ACTS)
                    .on(PREVIOUS_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID))
                .leftJoin(INVENTORY_POSITIONS)
                    .on(INVENTORY_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID))
                .leftJoin(INVENTORIES)
                    .on(INVENTORY_POSITIONS.INVENTORY_ID.eq(INVENTORIES.ID))
                .outerApply(tankerName)
                .where(buildCondition(searchCriteria, availableMtrClasses))
                .groupBy(TANKERLOADS.ID,
                        TANKERLOADS.CARGO_TYPE,
                        TANKER_NAME_ENGLISH,
                        TANKER_IMO,
                        TANKERS.FLAG,
                        DEPARTURE_PORT,
                        ARRIVAL_PORT,
                        TANKERS.ID)
                .orderBy(TANKERLOADS.CARGO_TYPE,
                        DEPARTURE_PORT,
                        TANKERLOADS.SHIPPING_DATE_SINCE);

        return query.fetch(r -> convert(r, cargoTypeConverter));
    }

    private Condition buildCondition(@NonNull ExportSummarySearchCriteria searchCriteria,
                                     @NonNull Table<? extends Record> availableMtrClasses) {
        LocalDate month = searchCriteria.getMonth().atDay(1);

        return trunc(TRANSSHIPMENT_ACTS.DATE, DatePart.MONTH).eq(month)
                .and(TANKERLOADS.DELETED.isFalse())
                .andNot(TANKERLOAD_POSITIONS.DELETED)
                .and(TANKERLOADS.READINESS_STATUS.eq(ReadinessStatus.COMPLETE.name()))
                .and(availableMtrClasses.field(CARGO_TYPE).in(CargoType.OIL.name(), CargoType.OIL_PRODUCT.name()))
                .and(buildUserRestrictionCondition(searchCriteria.getUsername(),
                        SHIPMENT_CONDITIONS.ID,
                        UUID.class,
                        UserRestrictionType.SHIPMENT_CONDITION))
                .and(buildProducerSalesPlaceRestriction(searchCriteria.getUsername(),
                        coalesce(SHIPMENTS.REFINERY_ID, INVENTORY_POSITIONS.REFINERY_ID, PLAN_BATCHES.PRODUCER_ID),
                        PLAN_BATCHES.SALES_PLACE_ID))
                .and(buildUserRestrictionCondition(searchCriteria.getUsername(),
                        MATERIAL_TECHNICAL_RESOURCES.ID,
                        UUID.class,
                        UserRestrictionType.PRODUCT))
                .and(permittedRouteNodeCondition(
                        searchCriteria.getUsername(),
                        coalesce(PREVIOUS_ACTS.TRANSSHIPMENT_POINT_ID,
                                PLAN_BATCHES.DEPARTURE_POINT_ID,
                                SHIPMENTS.DEPARTURE_STATION_ID,
                                INVENTORIES.TRANSSHIPMENT_POINT_ID),
                        TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID))
                .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name()))
                .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.SEA))
                .and(SHIPMENT_CONDITIONS.ID.eq(TANKERLOADS.SHIPMENT_CONDITION_ID));
    }

    private ExportSummaryPrintedForm.ExportDeal convert(Record r, CargoTypeConverter cargoTypeConverter) {
        BigDecimal value = r.get(MASS_FACT);

        return ExportSummaryPrintedForm.ExportDeal.builder()
                .cargoType(r.get(TANKERLOADS.CARGO_TYPE, cargoTypeConverter))
                .amount(value != null && value.signum() != 0
                        ? value.divide(BigDecimal.valueOf(1000), 6, RoundingMode.HALF_UP)
                        : null)
                .vesselName(r.get(TANKER_NAME_ENGLISH))
                .vesselImo(r.get(TANKER_IMO))
                .flagResidencyName(r.get(TANKERS.FLAG))
                .departurePort(r.get(DEPARTURE_PORT))
                .departureDate(convertToDate(r.get(LOADING_DATE)))
                .arrivalPort(r.get(ARRIVAL_PORT))
                .build();
    }
}
