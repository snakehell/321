package com.icicall.lukoil.superproject.db.uploads;

import com.icicall.lukoil.superproject.application.uploads.MailUploaderExecutionStatuses;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.uploads.MailUploaderExecutionStatus;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.MAIL_UPLOADER_EXECUTION_STATUS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MailUploaderExecutionStatusesImpl implements MailUploaderExecutionStatuses {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<MailUploaderExecutionStatus> findExecutionStatus() {
        val query = jooq.create()
                .selectFrom(MAIL_UPLOADER_EXECUTION_STATUS);
        return jooq.fetchOptional(query, MailUploaderExecutionStatus.class);
    }

    @Override
    @Transactional
    public void update(LocalDateTime lastExecutionTimestamp) {
        String query = "update mail_uploader_execution_status "
                + " set last_execution_timestamp = :last_execution_timestamp, "
                + " additional_messages_to_upload = null";
        entityManager.createNativeQuery(query)
                .setParameter("last_execution_timestamp", lastExecutionTimestamp)
                .executeUpdate();
    }
}
