package com.icicall.lukoil.superproject.db.shipments;

import com.icicall.lukoil.superproject.application.shipments.ShipmentsDeletionDataQuery;
import com.icicall.lukoil.superproject.common.shipments.TransshipmentActData;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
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

import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.tables.InventoryPositions.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VEHICLE_NUMBER;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.selectDistinct;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentsDeletionDataQueryImpl implements ShipmentsDeletionDataQuery {
    Jooq jooq;
    private static final Field<UUID> PRODUCER_ID = field("act_producer_id", UUID.class);
    private static final Field<UUID> DEPARTURE_POINT_ID = field("act_departure_point_id", UUID.class);

    @Override
    public List<TransshipmentActData> perform(@NonNull UUID shipmentId) {
        val cargoTypeConverter = new CargoTypeConverter();

        val operationPoint = ROUTE_NODES.as("operation_point");
        val materialId = field("material_id", UUID.class);
        val destinationPointId = field("destination_point_id", UUID.class);

        val positionsInfo = buildPositionsInfo();
        val tankerName = TankerNamesView.getTankerNameByDate(TRANSSHIPMENT_ACTS.TANKER_ID, TRANSSHIPMENT_ACTS.DATE);

        return jooq.create()
                .select(TRANSSHIPMENT_ACTS.NUMBER,
                        TRANSSHIPMENT_ACTS.DATE,
                        TRANSSHIPMENT_ACT_TYPES.NAME,
                        operationPoint.NAME,
                        coalesce(tankerName.field(TANKER_NAME_ENGLISH), TRANSSHIPMENT_ACTS.VEHICLE_NUMBER)
                                .as(VEHICLE_NUMBER),
                        TRANSSHIPMENT_ACTS.CARGO_TYPE,
                        TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID,
                        positionsInfo.field(PRODUCER_ID).as(PRODUCER_ID),
                        positionsInfo.field(DEPARTURE_POINT_ID).as(DEPARTURE_POINT_ID),
                        TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID.as(destinationPointId),
                        TRANSSHIPMENT_ACTS.MATERIAL_ID.as(materialId))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(operationPoint)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(operationPoint.ID))
                .crossApply(positionsInfo)
                .outerApply(tankerName)
                .where(buildCondition(shipmentId))
                .orderBy(TRANSSHIPMENT_ACTS.DATE.asc(),
                        TRANSSHIPMENT_ACTS.OPERATION.desc(),
                        TRANSSHIPMENT_ACT_TYPES.NAME.asc())
                .fetch(r -> TransshipmentActData.builder()
                        .number(r.get(TRANSSHIPMENT_ACTS.NUMBER))
                        .type(r.get(TRANSSHIPMENT_ACT_TYPES.NAME))
                        .operationPoint(r.get(operationPoint.NAME))
                        .date(r.get(TRANSSHIPMENT_ACTS.DATE))
                        .vehicleNumber(r.get(VEHICLE_NUMBER))
                        .producerId(r.get(PRODUCER_ID))
                        .shipmentConditionId(r.get(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID))
                        .cargoType(r.get(TRANSSHIPMENT_ACTS.CARGO_TYPE, cargoTypeConverter))
                        .departurePointId(r.get(DEPARTURE_POINT_ID))
                        .destinationPointId(r.get(destinationPointId))
                        .productId(r.get(materialId))
                        .build()
                );
    }

    private Condition buildCondition(UUID shipmentId) {
        val query = jooq.create()
                .selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(shipmentId)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                        .and(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)));

        return exists(query);
    }

    private Select<? extends Record> buildPositionsInfo() {
        val previousAct = TRANSSHIPMENT_ACTS.as("previous_act");
        val positionDeparturePointId = coalesce(
                previousAct.TRANSSHIPMENT_POINT_ID, SHIPMENTS.DEPARTURE_STATION_ID);

        return selectDistinct(coalesce(SHIPMENTS.REFINERY_ID, INVENTORY_POSITIONS.REFINERY_ID).as(PRODUCER_ID),
                    ROUTE_NODES.ID.as(DEPARTURE_POINT_ID))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .leftJoin(SHIPMENTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .leftJoin(previousAct)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(previousAct.ID))
                .leftJoin(ROUTE_NODES)
                    .on(positionDeparturePointId.eq(ROUTE_NODES.ID))
                .leftJoin(INVENTORY_POSITIONS)
                    .on(INVENTORY_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()));
    }
}
