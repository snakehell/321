package com.icicall.lukoil.superproject.db.transportationorders.orderservices;

import com.icicall.lukoil.superproject.application.transportationorders.orderservices.OrderServices;
import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderServicesImpl implements OrderServices {
    EntityManager entityManager;

    @Override
    public OrderService add(OrderService orderService) {
        return entityManager.merge(orderService);
    }

    @Override
    public void remove(OrderService orderService) {
        entityManager.remove(orderService);
    }
}
