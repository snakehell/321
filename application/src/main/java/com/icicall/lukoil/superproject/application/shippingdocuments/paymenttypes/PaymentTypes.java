package com.icicall.lukoil.superproject.application.shippingdocuments.paymenttypes;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentType;

import java.util.Optional;

public interface PaymentTypes {

    Optional<PaymentType> findByCode(String code);
}
