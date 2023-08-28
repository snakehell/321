package com.icicall.lukoil.superproject.db.transportationorders.paymentdocuments;

import com.icicall.lukoil.superproject.application.transportationorders.paymentdocuments.PaymentDocuments;
import com.icicall.lukoil.superproject.domain.main.transportationorders.PaymentDocument;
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
public class PaymentDocumentsImpl implements PaymentDocuments {
    EntityManager entityManager;

    @Override
    public PaymentDocument add(PaymentDocument paymentDocument) {
        return entityManager.merge(paymentDocument);
    }

    @Override
    public void remove(PaymentDocument paymentDocument) {
        entityManager.remove(paymentDocument);
    }
}
