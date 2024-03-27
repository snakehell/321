package com.icicall.lukoil.superproject.db.uploads;

import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEvents;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentEvent;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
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
    public UploadDocumentEvent get(@NonNull UUID id) {
        return entityManager.find(UploadDocumentEvent.class, id);
    }
}
