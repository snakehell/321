package com.icicall.lukoil.superproject.upload.files.importer.servicepayments;

import com.icicall.ideal.integrator.importer.api.EntitySaveStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.transportationorders.servicepayments.ServicePaymentService;
import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;
import com.icicall.lukoil.superproject.domain.main.transportationorders.ServicePayment;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ServicePaymentSaveStrategy implements EntitySaveStrategy<ServicePaymentsData> {
    ServicePaymentService servicePaymentService;

    @Override
    public Optional<ServicePaymentsData> save(ServicePaymentsData entity, Status.Builder<ServicePaymentsData> status) {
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

        return Optional.of(new ServicePaymentsData(updated));
    }

    private Collection<ServicePayment> buildToDelete(ServicePaymentsData entity) {
        return entity.getServices()
                        .stream()
                        .flatMap(s -> s.getPayments().stream())
                        .filter(s -> !entity.getUpdated().contains(s))
                        .collect(Collectors.toList());
    }
}
