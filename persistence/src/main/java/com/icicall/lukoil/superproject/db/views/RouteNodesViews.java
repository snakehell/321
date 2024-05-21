package com.icicall.lukoil.superproject.db.views;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import org.jooq.CommonTableExpression;
import org.jooq.Field;
import org.jooq.Record;

import javax.validation.constraints.NotNull;

import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORT_HUB_UNITS;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getField;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getTable;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.select;

public class RouteNodesViews {
    private static final Field<UUID> ROUTE_NODE_ID = field("route_node_id", UUID.class);

    public static CommonTableExpression<? extends Record> getRouteNodesAvailableInTransportHub(
            @NotNull UUID routeNodeId, @NotNull CargoType cargoType) {
        final String availableRouteNodesAndHubs = "available_route_nodes_and_hubs";

        return name(availableRouteNodesAndHubs)
                .as(select(coalesce(TRANSPORT_HUB_UNITS.TRANSPORT_HUB_ID, ROUTE_NODES.ID).as(ROUTE_NODE_ID))
                        .from(ROUTE_NODES)
                        .leftJoin(TRANSPORT_HUB_UNITS)
                            .on(TRANSPORT_HUB_UNITS.ROUTE_NODE_ID.eq(ROUTE_NODES.ID))
                        .where(ROUTE_NODES.ID.eq(routeNodeId))
                        .union(select(TRANSPORT_HUB_UNITS.ROUTE_NODE_ID.as(ROUTE_NODE_ID))
                                .from(TRANSPORT_HUB_UNITS, getTable(availableRouteNodesAndHubs))
                                .where(TRANSPORT_HUB_UNITS.TRANSPORT_HUB_ID.in(
                                        getField(availableRouteNodesAndHubs, ROUTE_NODE_ID))
                                        .and(TRANSPORT_HUB_UNITS.CARGO_TYPE.isNull()
                                                .or(TRANSPORT_HUB_UNITS.CARGO_TYPE.eq(cargoType.name())))))
                );
    }
}
