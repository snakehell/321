package com.icicall.lukoil.superproject.upload.files.importer.orderservices;

import com.icicall.lukoil.superproject.common.uploads.filescontent.ServiceDto;
import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.Value;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;

@Value
public class OrderServicesData {
    TransportationOrder transportationOrder;
    Collection<OrderService> currentServices;
    Collection<OrderService> updated;

    public OrderServicesData(TransportationOrder transportationOrder) {
        this(transportationOrder, transportationOrder.getServices());
    }

    public OrderServicesData(TransportationOrder transportationOrder, Collection<OrderService> currentServices) {
        this.transportationOrder = transportationOrder;
        this.currentServices = currentServices;
        this.updated = new ArrayList<>();
    }

    OrderService find(ServiceDto serviceDto) {
        OrderService orderService = currentServices.stream()
                .filter(s ->
                        Objects.equals(s.getProviderSerialNumber(), convert(serviceDto.getServiceProviderOrderNumber()))
                        && Objects.equals(s.getServiceSerialNumber(), convert(serviceDto.getServiceOrderNumber())))
                .findFirst()
                .orElseGet(() -> create(serviceDto));
        updated.add(orderService);
        return orderService;
    }

    private OrderService create(ServiceDto serviceDto) {
        OrderService orderService = new OrderService();
        orderService.setTransportationOrder(transportationOrder);
        orderService.setProviderSerialNumber(convert(serviceDto.getServiceProviderOrderNumber()));
        orderService.setServiceSerialNumber(convert(serviceDto.getServiceOrderNumber()));
        return orderService;
    }

    private int convert(@NotNull String code) {
        return ConversionUtils.convertToExistInteger(code);
    }
}
