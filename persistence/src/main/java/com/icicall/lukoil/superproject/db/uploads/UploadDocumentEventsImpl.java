package com.icicall.lukoil.superproject.db.uploads;

import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEvents;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentEvent;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.UploadDocumentContent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.List;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentEventsImpl implements UploadDocumentEvents {

    EntityManager entityManager;

    @Override
    @Transactional
    public UploadDocumentEvent add(UploadDocumentEvent uploadDocumentEvent) {
        return entityManager.merge(uploadDocumentEvent);
    }

    @Override
    public List<UploadDocumentContent> getFileContent(UUID uploadDocumentEventId) {
        return entityManager.createQuery(
                    "select sp from UploadDocumentContent sp where sp.uploadDocumentEvent.id = :uploadDocumentEventId",
                        UploadDocumentContent.class)
                .setParameter("uploadDocumentEventId", uploadDocumentEventId)
                .getResultList();
    }
}
