package com.icicall.lukoil.superproject.application.transportationorders.orderservices;

import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderServiceService {
    OrderServices orderServices;

    public Collection<OrderService> findByCode(String transportationOrderCode) {
        return orderServices.findForTransportationOrder(transportationOrderCode);
    }

    @Transactional
    public OrderService save(OrderService orderService) {
        return orderServices.add(orderService);
    }

    @Transactional
    public void remove(OrderService orderService) {
        orderServices.remove(orderService);
    }
}
