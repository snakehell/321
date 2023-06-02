package com.icicall.lukoil.superproject.application.transportationorders.servicepayments;

import com.icicall.lukoil.superproject.domain.main.transportationorders.ServicePayment;

public interface ServicePayments {

    ServicePayment add(ServicePayment servicePayment);

    void remove(ServicePayment servicePayment);
}
