package com.icicall.lukoil.superproject.upload.files.importer.orderservices;

import com.icicall.ideal.integrator.importer.api.EntitySaveStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.transportationorders.orderservices.OrderServiceService;
import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderServiceSaveStrategy implements EntitySaveStrategy<OrderServicesData> {
    OrderServiceService orderServiceService;

    @Override
    public Optional<OrderServicesData> save(OrderServicesData entity, Status.Builder<OrderServicesData> status) {
        buildToDelete(entity).forEach(orderServiceService::remove);

        List<OrderService> updated = entity.getUpdated()
                .stream()
                .map(orderServiceService::save)
                .collect(Collectors.toList());

        TransportationOrder transportationOrder = entity.getTransportationOrder();
        transportationOrder.setServices(updated);

        return Optional.of(new OrderServicesData(transportationOrder, updated));
    }

    private Collection<OrderService> buildToDelete(OrderServicesData entity) {
        Collection<OrderService> toDelete = new ArrayList<>(entity.getCurrentServices());
        toDelete.removeIf(p -> entity.getUpdated().contains(p));
        return toDelete;
    }
}
