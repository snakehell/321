package com.icicall.lukoil.superproject.db.uploads;

import com.icicall.lukoil.superproject.application.uploads.UploadDocumentNotifications;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentNotification;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.UPLOAD_DOCUMENT_NOTIFICATIONS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentNotificationsImpl implements UploadDocumentNotifications {

    EntityManager entityManager;
    Jooq jooq;

    @Override
    @Transactional
    public UploadDocumentNotification add(UploadDocumentNotification uploadDocumentNotification) {
        return entityManager.merge(uploadDocumentNotification);
    }

    @Override
    public Optional<String> findLastNotificationDetails(@NonNull UUID uploadDocumentEventId,
                                                        @NonNull String notifyType) {
        return jooq.create()
                .select(UPLOAD_DOCUMENT_NOTIFICATIONS.SERIALIZED_DETAILS)
                .from(UPLOAD_DOCUMENT_NOTIFICATIONS)
                .where(UPLOAD_DOCUMENT_NOTIFICATIONS.UPLOAD_DOCUMENT_EVENT_ID.eq(uploadDocumentEventId)
                        .and(UPLOAD_DOCUMENT_NOTIFICATIONS.NOTIFY_TYPE.equalIgnoreCase(notifyType)))
                .orderBy(UPLOAD_DOCUMENT_NOTIFICATIONS.TIMESTAMP.desc())
                .limit(1)
                .fetchOptional(r -> r.get(UPLOAD_DOCUMENT_NOTIFICATIONS.SERIALIZED_DETAILS));
    }
}
