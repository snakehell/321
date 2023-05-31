package com.icicall.lukoil.superproject.application.transportationorders.orderservices;

import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;

import java.util.Collection;

public interface OrderServices {

    Collection<OrderService> findForTransportationOrder(String transportationOrderCode);

    OrderService add(OrderService orderService);

    void remove(OrderService orderService);
}
