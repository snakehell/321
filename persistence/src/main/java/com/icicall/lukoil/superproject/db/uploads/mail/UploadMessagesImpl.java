package com.icicall.lukoil.superproject.db.uploads.mail;

import com.icicall.lukoil.superproject.application.uploads.mail.UploadMessages;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.uploads.mail.UploadMessage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.validation.constraints.NotBlank;

import static com.icicall.lukoil.superproject.db.Tables.UPLOAD_MESSAGES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadMessagesImpl implements UploadMessages {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public boolean isAlreadyProcessed(@NotBlank String messageId) {
        return jooq.create()
                .fetchCount(UPLOAD_MESSAGES, UPLOAD_MESSAGES.MESSAGE_ID.equalIgnoreCase(messageId)) > 0;
    }

    @Override
    @Transactional
    public UploadMessage add(UploadMessage uploadMessage) {
        return entityManager.merge(uploadMessage);
    }
}
