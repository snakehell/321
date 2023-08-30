package com.icicall.lukoil.superproject.application.transportationorders.paymentdocuments;

import com.icicall.lukoil.superproject.domain.main.transportationorders.PaymentDocument;

public interface PaymentDocuments {

    PaymentDocument add(PaymentDocument paymentDocument);

    void remove(PaymentDocument paymentDocument);
}
