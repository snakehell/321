package com.icicall.lukoil.superproject.application.transportationorders.paymenttypes;

import com.icicall.lukoil.superproject.domain.main.transportationorders.PaymentType;

import java.util.Optional;

public interface PaymentTypes {

    Optional<PaymentType> findByCode(String code);
}
