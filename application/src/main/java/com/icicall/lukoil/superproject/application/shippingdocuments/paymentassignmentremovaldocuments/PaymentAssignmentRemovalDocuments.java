package com.icicall.lukoil.superproject.application.shippingdocuments.paymentassignmentremovaldocuments;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentAssignmentRemovalDocument;

public interface PaymentAssignmentRemovalDocuments {

    PaymentAssignmentRemovalDocument add(PaymentAssignmentRemovalDocument paymentAssignmentRemovalDocument);

    void remove(PaymentAssignmentRemovalDocument paymentAssignmentRemovalDocument);
}
