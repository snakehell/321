package com.icicall.lukoil.superproject.upload.files.importer.servicepayments;

import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;
import com.icicall.lukoil.superproject.domain.main.transportationorders.ServicePayment;
import com.icicall.lukoil.superproject.domain.main.transportationorders.ServiceType;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.Value;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

import static com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils.THOUSAND;

@Value
public class ServicePaymentsData {
    CargoType cargoType;
    Collection<OrderService> services;
    Collection<ServicePayment> updated;

    public ServicePaymentsData(Collection<OrderService> services) {
        this.cargoType = services.stream()
                .findFirst()
                .map(OrderService::getTransportationOrder)
                .map(TransportationOrder::getPlanBatch)
                .map(PlanBatch::getCargoType)
                .orElseThrow(() -> new NoSuchElementException("No cargo type found"));
        this.services = services;
        this.updated = new ArrayList<>();
    }

    public Optional<OrderService> find(Counterparty serviceProvider,
                                       Integer providerSerialNumber,
                                       Integer serviceSerialNumber,
                                       ServiceType serviceType) {
        return services.stream()
                .filter(s -> Objects.equals(s.getServiceProvider(), serviceProvider)
                        && Objects.equals(s.getProviderSerialNumber(), providerSerialNumber)
                        && Objects.equals(s.getServiceSerialNumber(), serviceSerialNumber)
                        && Objects.equals(s.getServiceType(), serviceType))
                .findFirst();
    }

    public ServicePayment find(MaterialTechnicalResource service, OrderService orderService) {
        ServicePayment servicePayment = orderService.getPayments()
                .stream()
                .filter(p -> Objects.equals(p.getService(), service))
                .findFirst()
                .orElseGet(() -> {
                    ServicePayment newServicePayment = new ServicePayment();
                    newServicePayment.setService(service);
                    newServicePayment.setOrderService(orderService);
                    return newServicePayment;
                });
        updated.add(servicePayment);
        return servicePayment;
    }

    public ServicePayment findRelatedServicePayment(OrderService orderService, @NotNull ServicePayment source) {
        ServicePayment servicePayment = orderService.getPayments()
                .stream()
                .filter(p -> p.getRelatedServicePayment() != null)
                .filter(p -> Objects.equals(p.getRelatedServicePayment().getId(), source.getId()))
                .filter(p -> Objects.equals(p.getService(), orderService.getServiceType().getAttendantService()))
                .findFirst()
                .orElseGet(() -> {
                    ServicePayment newServicePayment = new ServicePayment();
                    newServicePayment.setService(orderService.getServiceType().getAttendantService());
                    newServicePayment.setOrderService(orderService);
                    newServicePayment.setRelatedServicePayment(source);
                    return newServicePayment;
                });
        updated.add(servicePayment);
        return servicePayment;
    }

    BigDecimal getCargoVolumeMultiplier() {
        return cargoType == CargoType.OIL
                ? THOUSAND
                : BigDecimal.ONE;
    }
}
