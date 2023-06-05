package com.icicall.lukoil.superproject.application.transportationorders.servicepayments;

import com.icicall.lukoil.superproject.domain.main.transportationorders.ServicePayment;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ServicePaymentService {
    ServicePayments servicePayments;

    @Transactional
    public ServicePayment save(ServicePayment servicePayment) {
        return servicePayments.add(servicePayment);
    }

    @Transactional
    public void remove(ServicePayment servicePayment) {
        servicePayments.remove(servicePayment);
    }
}
