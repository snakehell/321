package com.icicall.lukoil.superproject.application.shippingdocuments.orderservices;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.OrderService;

public interface OrderServices {

    OrderService add(OrderService orderService);

    void remove(OrderService orderService);
}
