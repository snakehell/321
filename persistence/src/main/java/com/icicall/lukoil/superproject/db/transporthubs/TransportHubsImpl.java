package com.icicall.lukoil.superproject.db.transporthubs;

import com.icicall.lukoil.superproject.application.transporthubs.TransportHubs;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORT_HUB_UNITS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportHubsImpl implements TransportHubs {
    Jooq jooq;

    @Override
    public Optional<RouteNode> findTransshipmentUnitFor(@NonNull RouteNode arrivalPoint,
                                                        @NonNull String transshipmentShipmentConditionCode,
                                                        @NonNull CargoType cargoType) {
        val arrivalTransportHubUnits = TRANSPORT_HUB_UNITS.as("arrival_transport_hub_units");
        val transshipmentTransportHubUnits = TRANSPORT_HUB_UNITS.as("transshipment_transport_hub_units");

        val query = jooq.create()
                .select(ROUTE_NODES.asterisk())
                .from(ROUTE_NODES)
                .join(transshipmentTransportHubUnits)
                    .on(transshipmentTransportHubUnits.ROUTE_NODE_ID.eq(ROUTE_NODES.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(SHIPMENT_CONDITIONS.ID.eq(transshipmentTransportHubUnits.SHIPMENT_CONDITION_ID))
                .join(arrivalTransportHubUnits)
                    .on(arrivalTransportHubUnits.TRANSPORT_HUB_ID.eq(transshipmentTransportHubUnits.TRANSPORT_HUB_ID))
                .where(arrivalTransportHubUnits.ROUTE_NODE_ID.eq(arrivalPoint.getId()))
                    .and(SHIPMENT_CONDITIONS.CODE.eq(transshipmentShipmentConditionCode))
                    .and(transshipmentTransportHubUnits.CARGO_TYPE.eq(cargoType.name())
                            .or(transshipmentTransportHubUnits.CARGO_TYPE.isNull()))
                .orderBy(transshipmentTransportHubUnits.CARGO_TYPE.asc().nullsLast())
                .limit(1);
        return jooq.fetchOptional(query, RouteNode.class);
    }
}
