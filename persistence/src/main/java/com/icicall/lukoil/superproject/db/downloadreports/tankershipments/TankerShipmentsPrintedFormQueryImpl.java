package com.icicall.lukoil.superproject.db.downloadreports.tankershipments;

import com.icicall.lukoil.superproject.application.downloadreports.tankershipments.TankerShipmentsPrintedFormQuery;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.downloadreports.tankershipments.TankerShipmentFlatRow;
import com.icicall.lukoil.superproject.common.web.downloadreports.tankershipments.TankerShipmentsSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActs;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Record;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToDate;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodeCondition;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.coalesce;

@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerShipmentsPrintedFormQueryImpl implements TankerShipmentsPrintedFormQuery {

    private static final TransshipmentActs PREVIOUS_ACTS = TRANSSHIPMENT_ACTS.as("previous_acts");
    Jooq jooq;

    @Override
    public List<TankerShipmentFlatRow> perform(@NonNull TankerShipmentsSearchCriteria searchCriteria) {
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());

        val query = jooq.create()
                .withRecursive(availableMtrClasses)
                .select(ROUTE_NODES.NAME,
                        COUNTERPARTIES.NAME,
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        SHIPMENTS.CONTRACT_NUMBER,
                        TRANSSHIPMENT_ACTS.DATE,
                        TRANSSHIPMENT_ACT_POSITIONS.VALUE)
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .join(ROUTE_NODES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(ROUTE_NODES.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(MATERIAL_TECHNICAL_RESOURCES.ID.eq(TRANSSHIPMENT_ACTS.MATERIAL_ID))
                .join(SHIPMENTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .join(COUNTERPARTIES)
                    .on(SHIPMENTS.REFINERY_ID.eq(COUNTERPARTIES.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .leftJoin(PREVIOUS_ACTS)
                    .on(PREVIOUS_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID))
                .where(buildCondition(searchCriteria, availableMtrClasses));

        return query.fetch(record -> TankerShipmentFlatRow.builder()
                .terminal(record.get(ROUTE_NODES.NAME))
                .refinery(record.get(COUNTERPARTIES.NAME))
                .material(record.get(MATERIAL_TECHNICAL_RESOURCES.NAME))
                .contract(record.get(SHIPMENTS.CONTRACT_NUMBER))
                .firstMonthDay(convertToDate(record.get(TRANSSHIPMENT_ACTS.DATE).withDayOfMonth(1)))
                .shipped(record.get(TRANSSHIPMENT_ACT_POSITIONS.VALUE))
                .build());
    }

    private Condition buildCondition(@NonNull TankerShipmentsSearchCriteria searchCriteria,
                                     @NonNull Table<? extends Record> availableMtrClasses) {
        LocalDate dateSince = searchCriteria.getSincePeriod().atDay(1);
        LocalDate dateTill = searchCriteria.getTillPeriod().atEndOfMonth();

        Condition condition = TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name())
                .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.SEA))
                .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse())
                .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                .and(TRANSSHIPMENT_ACTS.DATE.between(dateSince, dateTill))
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

        if (searchCriteria.getTerminalId() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(searchCriteria.getTerminalId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getRefineryIds())) {
            condition = condition.and(SHIPMENTS.REFINERY_ID.in(searchCriteria.getRefineryIds()));
        }

        return condition;
    }
}
