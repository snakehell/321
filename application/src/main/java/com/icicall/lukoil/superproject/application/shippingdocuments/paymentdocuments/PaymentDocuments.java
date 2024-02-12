package com.icicall.lukoil.superproject.application.shippingdocuments.paymentdocuments;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentDocument;

public interface PaymentDocuments {

    PaymentDocument add(PaymentDocument paymentDocument);

    void remove(PaymentDocument paymentDocument);
}
