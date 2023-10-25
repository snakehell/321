package com.icicall.lukoil.superproject.db.uploads.mail;

import com.icicall.lukoil.superproject.application.uploads.mail.UploadMessages;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.uploads.mail.UploadMessage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.validation.constraints.NotBlank;
import java.util.Optional;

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
        Condition searchCondition = UPLOAD_MESSAGES.MESSAGE_ID.equalIgnoreCase(messageId)
                .and(UPLOAD_MESSAGES.STATUS.eq(UploadMessage.Status.SUCCESS.name()));

        return jooq.create()
                .fetchCount(UPLOAD_MESSAGES, searchCondition) > 0;
    }

    @Override
    @Transactional
    public UploadMessage add(UploadMessage uploadMessage) {
        return entityManager.merge(uploadMessage);
    }

    @Override
    public Optional<UploadMessage> findByMessageId(String messageId) {
        val query = jooq.create()
                .selectFrom(UPLOAD_MESSAGES)
                .where(UPLOAD_MESSAGES.MESSAGE_ID.eq(messageId))
                .orderBy(UPLOAD_MESSAGES.UPLOAD_TIMESTAMP.desc())
                .limit(1);
        return jooq.fetchOptional(query, UploadMessage.class);
    }
}
