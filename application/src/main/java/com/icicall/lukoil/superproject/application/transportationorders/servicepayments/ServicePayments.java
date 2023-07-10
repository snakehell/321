package com.icicall.lukoil.superproject.application.transportationorders.servicepayments;

import com.icicall.lukoil.superproject.domain.main.transportationorders.ServicePayment;

import java.util.UUID;

public interface ServicePayments {

    ServicePayment get(UUID id);

    ServicePayment add(ServicePayment servicePayment);

    void remove(ServicePayment servicePayment);
}
