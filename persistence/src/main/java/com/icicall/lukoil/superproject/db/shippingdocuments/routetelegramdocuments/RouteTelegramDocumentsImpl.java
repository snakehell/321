package com.icicall.lukoil.superproject.db.shippingdocuments.routetelegramdocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.routetelegramdocuments.RouteTelegramDocuments;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.RouteTelegramDocument;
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
public class RouteTelegramDocumentsImpl implements RouteTelegramDocuments {
    EntityManager entityManager;

    @Override
    public RouteTelegramDocument add(RouteTelegramDocument routeTelegramDocument) {
        return entityManager.merge(routeTelegramDocument);
    }

    @Override
    public void remove(RouteTelegramDocument routeTelegramDocument) {
        entityManager.remove(routeTelegramDocument);
    }
}
