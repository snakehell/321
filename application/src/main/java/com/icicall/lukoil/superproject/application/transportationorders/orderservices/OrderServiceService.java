package com.icicall.lukoil.superproject.application.transportationorders.orderservices;

import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderServiceService {
    OrderServices orderServices;

    @Transactional
    public OrderService save(OrderService orderService) {
        return orderServices.add(orderService);
    }

    @Transactional
    public void remove(OrderService orderService) {
        orderServices.remove(orderService);
    }
}
