package com.icicall.lukoil.superproject.db.uploads;

import com.icicall.lukoil.superproject.application.uploads.UploadDocumentStages;
import com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageType;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.uploads.stages.UploadDocumentStage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.validation.constraints.NotNull;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.UPLOAD_DOCUMENT_STAGES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentStagesImpl implements UploadDocumentStages {

    EntityManager entityManager;
    Jooq jooq;

    @Override
    public Optional<UploadDocumentStage> find(@NotNull UUID uploadDocumentEventId,
                                              @NotNull UploadDocumentStageType type) {
        val query = jooq.create()
                .selectFrom(UPLOAD_DOCUMENT_STAGES)
                .where(UPLOAD_DOCUMENT_STAGES.UPLOAD_DOCUMENT_EVENT_ID.eq(uploadDocumentEventId)
                        .and(UPLOAD_DOCUMENT_STAGES.TYPE.eq(type.name())));
        return jooq.fetchOptional(query, UploadDocumentStage.class);
    }

    @Override
    @Transactional
    public UploadDocumentStage add(UploadDocumentStage uploadDocumentStage) {
        return entityManager.merge(uploadDocumentStage);
    }
}
