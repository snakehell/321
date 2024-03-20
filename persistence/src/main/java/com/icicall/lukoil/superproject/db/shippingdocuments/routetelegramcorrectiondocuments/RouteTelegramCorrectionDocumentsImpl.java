package com.icicall.lukoil.superproject.db.shippingdocuments.routetelegramcorrectiondocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.routetelegramcorrectiondocuments.RouteTelegramCorrectionDocuments;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.RouteTelegramCorrectionDocument;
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
public class RouteTelegramCorrectionDocumentsImpl implements RouteTelegramCorrectionDocuments {
    EntityManager entityManager;

    @Override
    public RouteTelegramCorrectionDocument add(RouteTelegramCorrectionDocument routeTelegramCorrectionDocument) {
        return entityManager.merge(routeTelegramCorrectionDocument);
    }

    @Override
    public void remove(RouteTelegramCorrectionDocument routeTelegramCorrectionDocument) {
        entityManager.remove(routeTelegramCorrectionDocument);
    }
}
