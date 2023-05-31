package com.icicall.lukoil.superproject.application.transportationorders.orderservices;

import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;

public interface OrderServices {

    OrderService add(OrderService orderService);

    void remove(OrderService orderService);
}
