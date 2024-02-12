package com.icicall.lukoil.superproject.upload.files.importer.orderservices;

import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServiceDto;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.OrderService;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.Value;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;

import static com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils.THOUSAND;

@Value
public class OrderServicesData {
    ShippingDocument shippingDocument;
    Collection<OrderService> currentServices;
    Collection<OrderService> updated;

    public OrderServicesData(ShippingDocument shippingDocument) {
        this(shippingDocument, shippingDocument.getServices());
    }

    public OrderServicesData(ShippingDocument shippingDocument, Collection<OrderService> currentServices) {
        this.shippingDocument = shippingDocument;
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

    BigDecimal getCargoVolumeMultiplier() {
        return shippingDocument.getPlanBatch().getCargoType() == CargoType.OIL
                ? THOUSAND
                : BigDecimal.ONE;
    }

    private OrderService create(ServiceDto serviceDto) {
        OrderService orderService = new OrderService();
        orderService.setShippingDocument(shippingDocument);
        orderService.setProviderSerialNumber(convert(serviceDto.getServiceProviderOrderNumber()));
        orderService.setServiceSerialNumber(convert(serviceDto.getServiceOrderNumber()));
        return orderService;
    }

    private int convert(@NotNull String code) {
        return ConversionUtils.convertToExistInteger(code);
    }
}
