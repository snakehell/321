package com.icicall.lukoil.superproject.db.shippingdocuments.orderremovaldocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.orderremovaldocuments.OrderRemovalDocuments;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.OrderRemovalDocument;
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
public class OrderRemovalDocumentsImpl implements OrderRemovalDocuments {
    EntityManager entityManager;

    @Override
    public OrderRemovalDocument add(OrderRemovalDocument orderRemovalDocument) {
        return entityManager.merge(orderRemovalDocument);
    }

    @Override
    public void remove(OrderRemovalDocument orderRemovalDocument) {
        entityManager.remove(orderRemovalDocument);
    }
}
