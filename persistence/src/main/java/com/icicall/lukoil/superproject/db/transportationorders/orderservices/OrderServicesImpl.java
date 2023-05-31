package com.icicall.lukoil.superproject.db.transportationorders.orderservices;

import com.icicall.lukoil.superproject.application.transportationorders.orderservices.OrderServices;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Collection;

import static com.icicall.lukoil.superproject.db.Tables.ORDER_SERVICES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORTATION_ORDERS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderServicesImpl implements OrderServices {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Collection<OrderService> findForTransportationOrder(String transportationOrderCode) {
        val query = jooq.create()
                .select()
                .from(ORDER_SERVICES)
                .join(TRANSPORTATION_ORDERS).on(ORDER_SERVICES.TRANSPORTATION_ORDER_ID.eq(TRANSPORTATION_ORDERS.ID))
                .where(TRANSPORTATION_ORDERS.EXTERNAL_CODE.equalIgnoreCase(transportationOrderCode));
        return jooq.fetch(query, OrderService.class);
    }

    @Override
    public OrderService add(OrderService orderService) {
        return entityManager.merge(orderService);
    }

    @Override
    public void remove(OrderService orderService) {
        entityManager.remove(orderService);
    }
}
