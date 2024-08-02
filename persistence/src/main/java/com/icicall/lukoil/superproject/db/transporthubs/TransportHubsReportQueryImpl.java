package com.icicall.lukoil.superproject.db.transporthubs;

import com.icicall.lukoil.superproject.application.transporthubs.TransportHubsReportQuery;
import com.icicall.lukoil.superproject.common.web.transporthubs.TransportHubReportDto;
import com.icicall.lukoil.superproject.common.web.transporthubs.TransportHubsSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORT_HUBS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORT_HUB_UNITS;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportHubsReportQueryImpl implements TransportHubsReportQuery {
    Jooq jooq;

    @Override
    public List<TransportHubReportDto> perform(@NonNull TransportHubsSearchCriteria searchCriteria) {
        val cargoTypeConverter = new CargoTypeConverter();

        val query = jooq.create()
                .select(TRANSPORT_HUBS.ID,
                        TRANSPORT_HUBS.NAME,
                        TRANSPORT_HUBS.ACTIVE,
                        TRANSPORT_HUB_UNITS.CARGO_TYPE,
                        ROUTE_NODES.CODE,
                        ROUTE_NODES.NAME,
                        SHIPMENT_CONDITIONS.NAME)
                .from(TRANSPORT_HUBS)
                .join(TRANSPORT_HUB_UNITS)
                    .on(TRANSPORT_HUB_UNITS.TRANSPORT_HUB_ID.eq(TRANSPORT_HUBS.ID))
                .join(ROUTE_NODES)
                    .on(ROUTE_NODES.ID.eq(TRANSPORT_HUB_UNITS.ROUTE_NODE_ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(SHIPMENT_CONDITIONS.ID.eq(TRANSPORT_HUB_UNITS.SHIPMENT_CONDITION_ID))
                .where(buildCondition(searchCriteria));

        return query.fetch(r -> TransportHubReportDto.builder()
                .id(r.get(TRANSPORT_HUBS.ID))
                .name(r.get(TRANSPORT_HUBS.NAME))
                .active(r.get(TRANSPORT_HUBS.ACTIVE))
                .cargoType(r.get(TRANSPORT_HUB_UNITS.CARGO_TYPE, cargoTypeConverter))
                .routeNodeCode(r.get(ROUTE_NODES.CODE))
                .routeNodeName(r.get(ROUTE_NODES.NAME))
                .shipmentConditionName(r.get(SHIPMENT_CONDITIONS.NAME))
                .build());
    }

    private Condition buildCondition(TransportHubsSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        UUID routeNodeId = searchCriteria.getRouteNodeId();
        if (routeNodeId != null) {
            condition = condition.andExists(selectOne()
                    .from(TRANSPORT_HUB_UNITS)
                    .where(TRANSPORT_HUB_UNITS.TRANSPORT_HUB_ID.eq(TRANSPORT_HUBS.ID))
                    .and(TRANSPORT_HUB_UNITS.ROUTE_NODE_ID.eq(routeNodeId)));
        }

        if (searchCriteria.getActive() != null) {
            condition = condition.and(TRANSPORT_HUBS.ACTIVE.eq(searchCriteria.getActive()));
        }

        return condition;
    }
}
