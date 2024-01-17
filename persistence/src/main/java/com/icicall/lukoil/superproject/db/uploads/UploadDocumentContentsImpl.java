package com.icicall.lukoil.superproject.db.uploads;

import com.icicall.lukoil.superproject.application.uploads.UploadDocumentContents;
import com.icicall.lukoil.superproject.domain.main.uploads.ProcessingStatus;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.UploadDocumentContent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentContentsImpl implements UploadDocumentContents {

    EntityManager entityManager;

    @Override
    @Transactional
    public UploadDocumentContent add(UploadDocumentContent fileContent) {
        return entityManager.merge(fileContent);
    }

    @Override
    public List<UploadDocumentContent> getFileContent(@NotNull UUID uploadDocumentEventId,
                                                      Collection<ProcessingStatus.Status> statuses) {
        return entityManager.createQuery(
                    "select sp from UploadDocumentContent sp "
                            + "where sp.uploadDocumentEvent.id = :uploadDocumentEventId "
                            + "   and ((:statuses) is null or sp.processingStatus.status in (:statuses)) ",
                        UploadDocumentContent.class)
                .setParameter("uploadDocumentEventId", uploadDocumentEventId)
                .setParameter("statuses", Objects.requireNonNullElse(statuses, List.<ProcessingStatus.Status>of()))
                .getResultList();
    }
}
