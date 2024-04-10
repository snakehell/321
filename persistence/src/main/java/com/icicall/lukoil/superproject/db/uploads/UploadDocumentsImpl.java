package com.icicall.lukoil.superproject.db.uploads;

import com.icicall.lukoil.superproject.application.uploads.UploadDocuments;
import com.icicall.lukoil.superproject.domain.docs.UploadDocument;
import com.icicall.lukoil.superproject.domain.docs.UploadDocumentHeader;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.List;
import java.util.UUID;

@Repository
@Transactional(transactionManager = "docsTransactionManager", readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentsImpl implements UploadDocuments {

    @Qualifier("docsEntityManagerFactory")
    EntityManager entityManager;

    @Override
    @Transactional(transactionManager = "docsTransactionManager")
    public void add(UploadDocument document) {
        entityManager.persist(document);
    }

    @Override
    @Transactional(transactionManager = "docsTransactionManager")
    public void removeByHeaderId(UUID headerId) {
        entityManager.remove(getDocumentByHeader(headerId));
    }

    @Override
    public boolean isExists(UUID headerId) {
        String query = "select count(udh) "
                + "from UploadDocumentHeader udh "
                + "where udh.id = :headerId";

        return (Long) entityManager.createQuery(query)
                .setParameter("headerId", headerId)
                .getSingleResult() > 0;
    }

    @Override
    public List<UploadDocumentHeader> getHeadersByEntityId(@NonNull UUID entityId) {
        var query = "select udh from UploadDocumentHeader udh where udh.entityId = :entityId";

        return entityManager.createQuery(query, UploadDocumentHeader.class)
                .setParameter("entityId", entityId)
                .getResultList();
    }

    @Override
    public UploadDocument getDocumentByHeader(UUID headerId) {
        var query = "select ud from UploadDocument ud where ud.header.id = :headerId";

        return entityManager.createQuery(query, UploadDocument.class)
                .setParameter("headerId", headerId)
                .getSingleResult();
    }
}
