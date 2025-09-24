package com.icicall.lukoil.superproject.db.transporthubs;

import com.icicall.lukoil.superproject.application.transporthubs.TransportHubs;
import com.icicall.lukoil.superproject.common.transporthubs.TransportationRouteNodeData;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.transporthubs.TransportHub;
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
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORT_HUBS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORT_HUB_UNITS;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.denseRank;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.partitionBy;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportHubsImpl implements TransportHubs {
    EntityManager entityManager;
    Jooq jooq;

    @Override
    public TransportHub get(@NonNull UUID id) {
        return entityManager.find(TransportHub.class, id);
    }

    @Override
    @Transactional
    public TransportHub add(TransportHub transportHub) {
        return entityManager.merge(transportHub);
    }

    @Override
    public List<RouteNode> findRouteNodesFor(@NonNull UUID transportHubId,
                                             @NonNull String cargoTypeName,
                                             String transportationTypeName) {
        Condition transportationTypeFilter = StringUtils.hasText(transportationTypeName)
                ? SHIPMENT_CONDITIONS.TRANSPORTATION_TYPE.eq(transportationTypeName)
                : noCondition();
        val query = jooq.create()
                .select(ROUTE_NODES.asterisk())
                .from(ROUTE_NODES)
                .join(TRANSPORT_HUB_UNITS).on(TRANSPORT_HUB_UNITS.ROUTE_NODE_ID.eq(ROUTE_NODES.ID))
                .join(SHIPMENT_CONDITIONS).on(SHIPMENT_CONDITIONS.ID.eq(TRANSPORT_HUB_UNITS.SHIPMENT_CONDITION_ID))
                .where(TRANSPORT_HUB_UNITS.TRANSPORT_HUB_ID.eq(transportHubId)
                        .and(TRANSPORT_HUB_UNITS.CARGO_TYPE.eq(cargoTypeName)
                                .or(TRANSPORT_HUB_UNITS.CARGO_TYPE.isNull()))
                        .and(transportationTypeFilter));
        return jooq.fetch(query, RouteNode.class);
    }

    @Override
    public Optional<RouteNode> findTransshipmentUnitFor(@NonNull UUID arrivalPointId,
                                                        @NonNull String transshipmentShipmentConditionCode,
                                                        @NonNull String cargoTypeName) {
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
                .where(arrivalTransportHubUnits.ROUTE_NODE_ID.eq(arrivalPointId))
                    .and(SHIPMENT_CONDITIONS.CODE.eq(transshipmentShipmentConditionCode))
                    .and(transshipmentTransportHubUnits.CARGO_TYPE.eq(cargoTypeName)
                            .or(transshipmentTransportHubUnits.CARGO_TYPE.isNull()))
                .orderBy(transshipmentTransportHubUnits.CARGO_TYPE.asc().nullsLast())
                .limit(1);
        return jooq.fetchOptional(query, RouteNode.class);
    }

    @Override
    public List<RouteNode> findTransshipmentUnitsFor(@NonNull UUID routeNodeId,
                                                     String transshipmentShipmentConditionCode,
                                                     @NonNull String cargoTypeName) {
        val routeNodeTransportHubUnits = TRANSPORT_HUB_UNITS.as("route_node_transport_hub_units");
        val transshipmentTransportHubUnits = TRANSPORT_HUB_UNITS.as("transshipment_transport_hub_units");
        val routeNode = field("route_node", UUID.class);
        val rankRouteNode = field("rank_route_node", Integer.class);

        Condition filterRouteNodesCondition = routeNodeTransportHubUnits.ROUTE_NODE_ID.eq(routeNodeId)
                .and(transshipmentTransportHubUnits.CARGO_TYPE.eq(cargoTypeName)
                        .or(transshipmentTransportHubUnits.CARGO_TYPE.isNull()));

        if (StringUtils.hasText(transshipmentShipmentConditionCode)) {
            filterRouteNodesCondition = filterRouteNodesCondition.and(
                    SHIPMENT_CONDITIONS.CODE.eq(transshipmentShipmentConditionCode.trim()));
        }

        val filterRouteNodes = select(transshipmentTransportHubUnits.ROUTE_NODE_ID.as(routeNode),
                denseRank()
                        .over(partitionBy(transshipmentTransportHubUnits.TRANSPORT_HUB_ID,
                                transshipmentTransportHubUnits.SHIPMENT_CONDITION_ID)
                                .orderBy(transshipmentTransportHubUnits.CARGO_TYPE.asc().nullsLast()))
                        .as(rankRouteNode))
                .from(transshipmentTransportHubUnits)
                .join(routeNodeTransportHubUnits)
                    .on(routeNodeTransportHubUnits.TRANSPORT_HUB_ID.eq(transshipmentTransportHubUnits.TRANSPORT_HUB_ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(SHIPMENT_CONDITIONS.ID.eq(transshipmentTransportHubUnits.SHIPMENT_CONDITION_ID))
                .where(filterRouteNodesCondition);

        val query = jooq.create()
                .selectFrom(ROUTE_NODES)
                .where(ROUTE_NODES.ID.in(
                        select(filterRouteNodes.field(routeNode))
                                .from(filterRouteNodes)
                                .where(filterRouteNodes.field(rankRouteNode).eq(1))));
        return jooq.fetch(query, RouteNode.class);
    }

    @Override
    public Set<TransportationRouteNodeData> findTransportRouteNodes(@NonNull Collection<UUID> routeNodesIds) {
        Field<UUID> transportRouteNodeId = field("transport_route_node_id", UUID.class);
        Field<Boolean> transportHubExists = field("additional_documents_exists", Boolean.class);

        val query = jooq.create()
                .select(coalesce(TRANSPORT_HUBS.ID, ROUTE_NODES.ID).as(transportRouteNodeId),
                        field(exists(checkTransportHubExists())).as(transportHubExists))
                .from(TRANSPORT_HUBS)
                .join(TRANSPORT_HUB_UNITS).on(TRANSPORT_HUBS.ID.eq(TRANSPORT_HUB_UNITS.TRANSPORT_HUB_ID))
                .rightJoin(ROUTE_NODES).on(TRANSPORT_HUB_UNITS.ROUTE_NODE_ID.eq(ROUTE_NODES.ID))
                .where(ROUTE_NODES.ID.in(routeNodesIds));

        List<TransportationRouteNodeData> transportHubs = query.fetch(r ->
                TransportationRouteNodeData.builder()
                .id(r.get(transportRouteNodeId))
                .isRelatedToTransportHub(r.get(transportHubExists))
                .build());
        return Set.copyOf(transportHubs);
    }

    private Select<? extends Record> checkTransportHubExists() {
        return selectOne()
                .from(TRANSPORT_HUBS)
                .join(TRANSPORT_HUB_UNITS).on(TRANSPORT_HUBS.ID.eq(TRANSPORT_HUB_UNITS.TRANSPORT_HUB_ID))
                .where(TRANSPORT_HUB_UNITS.ROUTE_NODE_ID.eq(ROUTE_NODES.ID));
    }
}
