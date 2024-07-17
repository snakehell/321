package com.icicall.lukoil.superproject.db.downloadreports.productmovements;

import com.icicall.lukoil.superproject.application.downloadreports.productmovements.ProductMovementsPrintedFormPositionsQuery;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.downloadreports.productmovements.ProductMovementsFlatRowDto;
import com.icicall.lukoil.superproject.common.web.downloadreports.productmovements.ProductMovementsSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.tables.RouteNodes;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActs;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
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
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.buildActualLoadingDataJoin;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodeCondition;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.trunc;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductMovementsPrintedFormPositionsQueryImpl implements ProductMovementsPrintedFormPositionsQuery {
    private static final RouteNodes OPERATION_STATIONS = ROUTE_NODES.as("OPERATION_STATIONS");
    private static final RouteNodes DEPARTURE_STATIONS = ROUTE_NODES.as("DEPARTURE_STATIONS");
    private static final Field<BigDecimal> TANKER_SHIPMENT = field("TANKER_SHIPMENT", BigDecimal.class);
    private static final TransshipmentActs PREVIOUS_ACTS = TRANSSHIPMENT_ACTS.as("previous_acts");

    Jooq jooq;

    @Override
    public List<ProductMovementsFlatRowDto> perform(@NonNull ProductMovementsSearchCriteria searchCriteria) {
        val actualLoadingData = buildActualLoadingDataJoin(TANKERLOADS.ID);
        val dateForTankerName = when(TANKERLOADS.TRANSFERRING,
                QueryUtils.getLastDayOfMonthForYearMonth(TANKERLOADS.PLAN_BATCH_TILL))
                .otherwise(TANKERLOADS.SHIPPING_DATE_TILL);
        val tankerName = TankerNamesView.getTankerNameByDate(TANKERS.ID, dateForTankerName);
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());

        val query = jooq.create()
                .withRecursive(availableMtrClasses)
                .select(TANKERLOAD_POSITIONS.ID,
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        SHIPMENTS.CONTRACT_NUMBER,
                        OPERATION_STATIONS.NAME,
                        DEPARTURE_STATIONS.NAME,
                        TANKERLOAD_POSITIONS.NET_VOLUME,
                        sum(TRANSSHIPMENT_ACT_POSITIONS.VALUE).as(TANKER_SHIPMENT),
                        TANKERLOADS.SHIPPING_DATE_SINCE,
                        TANKERLOADS.SHIPPING_DATE_TILL,
                        TRANSSHIPMENT_ACTS.DATE,
                        tankerName.field(TANKER_NAME_ENGLISH),
                        TRANSSHIPMENT_ACTS.NUMBER)
                .from(TANKERLOADS)
                .join(TANKERLOAD_POSITIONS)
                    .on(TANKERLOADS.ID.eq(TANKERLOAD_POSITIONS.TANKERLOAD_ID))
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TANKERLOAD_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID))
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .join(SHIPMENTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(TRANSSHIPMENT_ACTS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(OPERATION_STATIONS)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(OPERATION_STATIONS.ID))
                .leftJoin(DEPARTURE_STATIONS)
                    .on(SHIPMENTS.DEPARTURE_STATION_ID.eq(DEPARTURE_STATIONS.ID))
                .join(TANKERS)
                    .on(TANKERLOADS.TANKER_ID.eq(TANKERS.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .leftJoin(PREVIOUS_ACTS)
                    .on(PREVIOUS_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID))
                .outerApply(tankerName)
                .where(buildCondition(searchCriteria, availableMtrClasses))
                .groupBy(TANKERLOAD_POSITIONS.ID,
                         MATERIAL_TECHNICAL_RESOURCES.NAME,
                         SHIPMENTS.CONTRACT_NUMBER,
                         OPERATION_STATIONS.NAME,
                         DEPARTURE_STATIONS.NAME,
                         TANKERLOAD_POSITIONS.NET_VOLUME,
                         TANKERLOADS.SHIPPING_DATE_SINCE,
                         TANKERLOADS.SHIPPING_DATE_TILL,
                         tankerName.field(TANKER_NAME_ENGLISH),
                         TRANSSHIPMENT_ACTS.DATE,
                         TRANSSHIPMENT_ACTS.NUMBER);

        return query.fetch(this::buildRow);
    }

    private Condition buildCondition(@NonNull ProductMovementsSearchCriteria searchCriteria,
                                     @NonNull Table<? extends Record> availableMtrClasses) {
        LocalDate monthStart = searchCriteria.getMonth().atDay(1);

        return TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.isNull())
                .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name()))
                .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.SEA))
                .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse())
                .and((TANKERLOADS.PLAN_BATCH_SINCE.le(monthStart)
                        .and(TANKERLOADS.PLAN_BATCH_TILL.ge(monthStart)))
                        .or(trunc(TRANSSHIPMENT_ACTS.DATE, DatePart.MONTH).eq(monthStart)))
                .and(availableMtrClasses.field(CARGO_TYPE).eq(CargoType.OIL_PRODUCT.name()))
                .and(buildUserRestrictionCondition(searchCriteria.getUsername(),
                        SHIPMENT_CONDITIONS.ID,
                        UUID.class,
                        UserRestrictionType.SHIPMENT_CONDITION))
                .and(buildUserRestrictionCondition(searchCriteria.getUsername(),
                        SHIPMENTS.REFINERY_ID,
                        UUID.class,
                        UserRestrictionType.PRODUCER))
                .and(buildUserRestrictionCondition(searchCriteria.getUsername(),
                        MATERIAL_TECHNICAL_RESOURCES.ID,
                        UUID.class,
                        UserRestrictionType.PRODUCT))
                .and(permittedRouteNodeCondition(
                        searchCriteria.getUsername(),
                        coalesce(PREVIOUS_ACTS.TRANSSHIPMENT_POINT_ID,
                                SHIPMENTS.DEPARTURE_STATION_ID),
                        TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID));
    }

    private ProductMovementsFlatRowDto buildRow(Record r) {
        return ProductMovementsFlatRowDto.builder()
                .tankerloadPositionId(r.get(TANKERLOAD_POSITIONS.ID))
                .product(r.get(MATERIAL_TECHNICAL_RESOURCES.NAME))
                .contract(r.get(SHIPMENTS.CONTRACT_NUMBER))
                .port(r.get(OPERATION_STATIONS.NAME))
                .dispatchStation(r.get(DEPARTURE_STATIONS.NAME))
                .monthPlan(r.get(TANKERLOAD_POSITIONS.NET_VOLUME))
                .tankerShipment(r.get(TANKER_SHIPMENT))
                .shippingDateSince(r.get(TANKERLOADS.SHIPPING_DATE_SINCE))
                .shippingDateTill(r.get(TANKERLOADS.SHIPPING_DATE_TILL))
                .actualLoadingDate(DateUtils.convertToDate(r.get(TRANSSHIPMENT_ACTS.DATE)))
                .tanker(r.get(TANKER_NAME_ENGLISH))
                .blNumber(r.get(TRANSSHIPMENT_ACTS.NUMBER))
                .build();
    }
}
