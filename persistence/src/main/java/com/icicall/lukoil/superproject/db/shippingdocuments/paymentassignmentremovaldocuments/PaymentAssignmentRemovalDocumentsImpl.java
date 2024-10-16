package com.icicall.lukoil.superproject.db.shippingdocuments.paymentassignmentremovaldocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.paymentassignmentremovaldocuments.PaymentAssignmentRemovalDocuments;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentAssignmentRemovalDocument;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentAssignmentRemovalDocumentsImpl implements PaymentAssignmentRemovalDocuments {
    EntityManager entityManager;

    @Override
    public PaymentAssignmentRemovalDocument add(PaymentAssignmentRemovalDocument paymentAssignmentRemovalDocument) {
        return entityManager.merge(paymentAssignmentRemovalDocument);
    }

    @Override
    public void remove(PaymentAssignmentRemovalDocument paymentAssignmentRemovalDocument) {
        entityManager.remove(paymentAssignmentRemovalDocument);
    }
}
