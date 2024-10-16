package com.icicall.lukoil.superproject.upload.files.importer.orderservices;

import com.icicall.lukoil.superproject.application.shippingdocuments.orderservices.OrderServiceService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.OrderService;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySaveStrategy;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderServiceSaveStrategy implements EntitySaveStrategy<OrderServicesData> {
    OrderServiceService orderServiceService;

    @Override
    public OrderServicesData save(OrderServicesData entity, UploadResult.Builder<OrderServicesData> status) {
        buildToDelete(entity).forEach(orderServiceService::remove);

        List<OrderService> updated = entity.getUpdated()
                .stream()
                .map(orderServiceService::save)
                .collect(Collectors.toList());

        ShippingDocument shippingDocument = entity.getShippingDocument();
        shippingDocument.setServices(updated);

        return new OrderServicesData(shippingDocument, updated);
    }

    private Collection<OrderService> buildToDelete(OrderServicesData entity) {
        Collection<OrderService> toDelete = new ArrayList<>(entity.getCurrentServices());
        toDelete.removeIf(p -> entity.getUpdated().contains(p));
        return toDelete;
    }
}
