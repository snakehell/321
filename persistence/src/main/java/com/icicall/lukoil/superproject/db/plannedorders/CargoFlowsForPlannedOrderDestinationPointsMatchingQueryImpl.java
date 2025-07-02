package com.icicall.lukoil.superproject.db.plannedorders;

import com.icicall.lukoil.superproject.application.plannedorders.CargoFlowsForPlannedOrderDestinationPointsMatchingQuery;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.CargoFlowsForDestinationPointsMatchingParam;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.CARGO_FLOWS;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoFlowsForPlannedOrderDestinationPointsMatchingQueryImpl
        implements CargoFlowsForPlannedOrderDestinationPointsMatchingQuery {

    Jooq jooq;

    @Override
    public List<CargoFlowDto> perform(@NonNull List<CargoFlowsForDestinationPointsMatchingParam> params) {
        Condition totalCondition = noCondition();
        for (CargoFlowsForDestinationPointsMatchingParam param : params) {
            Condition condition = noCondition();

            if (param.getProducerId() != null) {
                condition = condition.and(CARGO_FLOWS.PRODUCER_ID.eq(param.getProducerId()));
            }

            if (param.getDeparturePointId() != null) {
                condition = condition.and(CARGO_FLOWS.DEPARTURE_POINT_ID.eq(param.getDeparturePointId()));
            }

            if (param.getSalesPlaceId() != null) {
                condition = condition.and(CARGO_FLOWS.SALES_PLACES_ID.eq(param.getSalesPlaceId()));
            }

            totalCondition = totalCondition.or(condition);
        }

        val query = jooq.create()
                .select(CARGO_FLOWS.ID,
                        CARGO_FLOWS.PRODUCER_ID,
                        CARGO_FLOWS.DEPARTURE_POINT_ID,
                        CARGO_FLOWS.SALES_PLACES_ID,
                        ROUTE_NODES.ID,
                        ROUTE_NODES.NAME,
                        ROUTE_NODES.CODE)
                .from(CARGO_FLOWS)
                .leftJoin(ROUTE_NODES)
                    .on(CARGO_FLOWS.DESTINATION_POINT_ID.eq(ROUTE_NODES.ID))
                .where(totalCondition);

        return query.fetch(r -> {
            CounterpartyDto producer = CounterpartyDto.builder()
                    .id(r.get(CARGO_FLOWS.PRODUCER_ID))
                    .build();

            RouteNodeDto departurePoint = RouteNodeDto.builder()
                    .id(r.get(CARGO_FLOWS.DEPARTURE_POINT_ID))
                    .build();

            SalesPlaceDto salesPlace = SalesPlaceDto.builder()
                    .id(r.get(CARGO_FLOWS.SALES_PLACES_ID))
                    .build();

            RouteNodeDto destinationPoint = RouteNodeDto.builder()
                    .id(r.get(ROUTE_NODES.ID))
                    .name(r.get(ROUTE_NODES.NAME))
                    .code(r.get(ROUTE_NODES.CODE))
                    .build();

            return CargoFlowDto.builder()
                    .id(r.get(CARGO_FLOWS.ID))
                    .producer(producer)
                    .departurePoint(departurePoint)
                    .salesPlace(salesPlace)
                    .destinationPoint(destinationPoint)
                    .build();
        });
    }
}
