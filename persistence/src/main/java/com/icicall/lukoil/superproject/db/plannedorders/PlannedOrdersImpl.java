package com.icicall.lukoil.superproject.db.plannedorders;

import com.icicall.lukoil.superproject.application.plannedorders.PlannedOrders;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrdersSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.plannedorders.PlannedOrder;
import com.icicall.lukoil.superproject.domain.main.plannedorders.PlannedOrderItem;
import com.icicall.lukoil.superproject.domain.main.plannedorders.ProducerRouteNode;
import com.icicall.lukoil.superproject.domain.main.plannedorders.Setting;
import com.icicall.lukoil.superproject.domain.main.plannedorders.SettingSalesPlace;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.PLANNED_ORDERS;
import static com.icicall.lukoil.superproject.db.Tables.PLANNED_ORDER_ITEMS;
import static com.icicall.lukoil.superproject.db.Tables.PLANNED_ORDER_SETTINGS;
import static com.icicall.lukoil.superproject.db.Tables.PRODUCERS_ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SETTING_SALES_PLACES;
import static com.icicall.lukoil.superproject.db.plannedorders.PlannedOrdersGeneralInfoView.buildCondition;
import static com.icicall.lukoil.superproject.db.views.ProducerSalesPlaceRestrictionConditionBuilder.buildProducerSalesPlaceRestriction;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.selectOne;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlannedOrdersImpl implements PlannedOrders {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<PlannedOrder> find(@NonNull PlannedOrdersSearchCriteria searchCriteria) {
        val query = jooq.create()
                .selectFrom(PLANNED_ORDERS)
                .where(buildCondition(searchCriteria))
                .orderBy(PLANNED_ORDERS.CHANGE_NUMBER.desc())
                .limit(1);
        return jooq.fetchOptional(query, PlannedOrder.class);
    }

    @Override
    public PlannedOrder get(UUID id) {
        return entityManager.find(PlannedOrder.class, id);
    }

    @Override
    @Transactional
    public PlannedOrder add(PlannedOrder plannedOrder) {
        return entityManager.merge(plannedOrder);
    }

    @Override
    public Collection<Integer> getVersions(@NonNull PlannedOrdersSearchCriteria searchCriteria) {
        return jooq.create()
                .select(PLANNED_ORDERS.CHANGE_NUMBER)
                .from(PLANNED_ORDERS)
                .where(buildCondition(searchCriteria))
                .fetch(r -> r.get(PLANNED_ORDERS.CHANGE_NUMBER));
    }

    @Override
    public List<PlannedOrderItem> getItems(@NonNull UUID plannedOrderId, @NonNull String username) {
        val query = jooq.create()
                .selectFrom(PLANNED_ORDER_ITEMS)
                .where(PLANNED_ORDER_ITEMS.PLANNED_ORDER_ID.eq(plannedOrderId)
                        .and(buildProducerSalesPlaceRestriction(username,
                                PLANNED_ORDER_ITEMS.PRODUCER_ID,
                                PLANNED_ORDER_ITEMS.SALES_PLACE_ID)));

        return jooq.fetch(query, PlannedOrderItem.class);
    }

    @Override
    public List<Setting> getSettings(@NonNull UUID plannedOrderId) {
        val query = jooq.create()
                .selectFrom(PLANNED_ORDER_SETTINGS)
                .where(PLANNED_ORDER_SETTINGS.PLANNED_ORDER_ID.eq(plannedOrderId));

        return jooq.fetch(query, Setting.class);
    }

    @Override
    public List<ProducerRouteNode> getProducerRouteNodes(@NonNull UUID plannedOrderId, @NonNull String username) {
        val query = jooq.create()
                .select(PRODUCERS_ROUTE_NODES.asterisk())
                .from(PRODUCERS_ROUTE_NODES)
                .join(PLANNED_ORDER_SETTINGS)
                    .on(PLANNED_ORDER_SETTINGS.ID.eq(PRODUCERS_ROUTE_NODES.SETTING_ID))
                .where(PLANNED_ORDER_SETTINGS.PLANNED_ORDER_ID.eq(plannedOrderId)
                        .and(existAssociatedRestrictedItems(PLANNED_ORDER_SETTINGS.PLANNED_ORDER_ID,
                                inline(null, UUID.class),
                                PRODUCERS_ROUTE_NODES.PRODUCER_ID,
                                PRODUCERS_ROUTE_NODES.DEPARTURE_POINT_ID,
                                username)));

        return jooq.fetch(query, ProducerRouteNode.class);
    }

    @Override
    public List<SettingSalesPlace> getSettingSalesPlaces(@NonNull UUID plannedOrderId, @NonNull String username) {
        val query = jooq.create()
                .select(SETTING_SALES_PLACES.asterisk())
                .from(SETTING_SALES_PLACES)
                .join(PLANNED_ORDER_SETTINGS)
                    .on(PLANNED_ORDER_SETTINGS.ID.eq(SETTING_SALES_PLACES.SETTING_ID))
                .leftJoin(PRODUCERS_ROUTE_NODES)
                    .on(PRODUCERS_ROUTE_NODES.ID.eq(SETTING_SALES_PLACES.PRODUCER_ROUTE_NODE_ID))
                .where(PLANNED_ORDER_SETTINGS.PLANNED_ORDER_ID.eq(plannedOrderId)
                        .and(existAssociatedRestrictedItems(PLANNED_ORDER_SETTINGS.PLANNED_ORDER_ID,
                                SETTING_SALES_PLACES.SALES_PLACE_ID,
                                PRODUCERS_ROUTE_NODES.PRODUCER_ID,
                                PRODUCERS_ROUTE_NODES.DEPARTURE_POINT_ID,
                                username)));

        return jooq.fetch(query, SettingSalesPlace.class);
    }

    private Condition existAssociatedRestrictedItems(@NonNull Field<UUID> plannedOrderId,
                                                     @NonNull Field<UUID> salesPlaceId,
                                                     @NonNull Field<UUID> producerId,
                                                     @NonNull Field<UUID> departurePointId,
                                                     @NonNull String username) {

        return exists(selectOne()
                .from(PLANNED_ORDER_ITEMS)
                .where(PLANNED_ORDER_ITEMS.PLANNED_ORDER_ID.eq(plannedOrderId)
                        .and(salesPlaceId.isNull().or(PLANNED_ORDER_ITEMS.SALES_PLACE_ID.eq(salesPlaceId)))
                        .and(producerId.isNull().or(PLANNED_ORDER_ITEMS.PRODUCER_ID.eq(producerId)))
                        .and(departurePointId.isNull().or(PLANNED_ORDER_ITEMS.DEPARTURE_POINT_ID.eq(departurePointId)))
                        .and(buildProducerSalesPlaceRestriction(username,
                                PLANNED_ORDER_ITEMS.PRODUCER_ID,
                                PLANNED_ORDER_ITEMS.SALES_PLACE_ID))));
    }

    @Override
    @Transactional
    public void remove(@NonNull PlannedOrder plannedOrder) {
        entityManager.remove(plannedOrder);
    }
}
