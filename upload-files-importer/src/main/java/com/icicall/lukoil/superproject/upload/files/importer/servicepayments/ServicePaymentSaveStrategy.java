package com.icicall.lukoil.superproject.upload.files.importer.servicepayments;

import com.icicall.lukoil.superproject.application.shippingdocuments.servicepayments.ServicePaymentService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.OrderService;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ServicePayment;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySaveStrategy;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ServicePaymentSaveStrategy implements EntitySaveStrategy<ServicePaymentsData> {
    ServicePaymentService servicePaymentService;

    @Override
    public ServicePaymentsData save(ServicePaymentsData entity, UploadResult.Builder<ServicePaymentsData> status) {
        //TODO: refactor!
        buildToDelete(entity).stream()
                .peek(p -> p.setDeleted(true))
                .forEach(servicePaymentService::save);

        List<OrderService> updated = entity.getUpdated()
                .stream()
                .map(servicePaymentService::save)
                .map(ServicePayment::getOrderService)
                .distinct()
                .collect(Collectors.toList());

        return new ServicePaymentsData(updated);
    }

    private Collection<ServicePayment> buildToDelete(ServicePaymentsData entity) {
        return entity.getServices()
                        .stream()
                        .flatMap(s -> s.getPayments().stream())
                        .filter(s -> !entity.getUpdated().contains(s))
                        .collect(Collectors.toList());
    }
}
