package com.icicall.lukoil.superproject.db.transportationorders.routetelegramdocuments;

import com.icicall.lukoil.superproject.application.transportationorders.routetelegramdocuments.RouteTelegramDocuments;
import com.icicall.lukoil.superproject.domain.main.transportationorders.RouteTelegramDocument;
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
