package com.icicall.lukoil.superproject.domain.main.uploads;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.Instant;

/**
 * Статус работы коннектора БД для конвертера.
 */
//TODO: get rid
@Entity
@Table(name = "mail_uploader_execution_status")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MailUploaderExecutionStatus {
    /**
     * Дата/время последней успешной загрузки.
     */
    @Id
    @Column(name = "last_execution_timestamp", nullable = false)
    @EqualsAndHashCode.Include
    Instant lastExecutionTimestamp = Instant.now();

    /**
     * Список Message-ID (разделитель ";") для повторной загрузки.
     */
    @Column(name = "additional_messages_to_upload")
    String additionalMessagesToUpload;
}
