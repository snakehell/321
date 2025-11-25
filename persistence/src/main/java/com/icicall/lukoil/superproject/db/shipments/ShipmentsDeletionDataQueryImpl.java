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

    @Override
    public List<TransshipmentActData> perform(@NonNull UUID shipmentId) {
        val cargoTypeConverter = new CargoTypeConverter();

        val operationPoint = ROUTE_NODES.as("operation_point");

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
                        positionsInfo.field(PRODUCER_ID).as(PRODUCER_ID))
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
                        .cargoType(r.get(TRANSSHIPMENT_ACTS.CARGO_TYPE, cargoTypeConverter))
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
        return selectDistinct(coalesce(SHIPMENTS.REFINERY_ID, INVENTORY_POSITIONS.REFINERY_ID).as(PRODUCER_ID))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .leftJoin(SHIPMENTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .leftJoin(INVENTORY_POSITIONS)
                    .on(INVENTORY_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()));
    }
}
