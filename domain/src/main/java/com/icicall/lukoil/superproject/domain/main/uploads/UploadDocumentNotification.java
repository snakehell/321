package com.icicall.lukoil.superproject.domain.main.uploads;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

/**
 * Уведомления по результатам загрузки файлов.
 */
@Entity
@Table(name = "upload_document_notifications")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UploadDocumentNotification {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Событие загрузки файла.
     */
    @Column(name = "upload_document_event_id", columnDefinition = "uuid", nullable = false)
    @NotNull
    UUID uploadDocumentEventId;

    /**
     * Дата и время.
     */
    @Column(name = "timestamp", nullable = false)
    @NotNull
    Instant timestamp;

    /**
     * Тип уведомления.
     */
    @Column(name = "notify_type", nullable = false)
    @NotBlank
    String notifyType;

    /**
     * Признак исключения из отправки.
     */
    //TODO: get rid
    @Column(name = "skipped", nullable = false)
    boolean skipped = false;

    /**
     * Информация об уведомлении в сериализованном виде (JSON).
     */
    @Column(name = "serialized_details")
    String serializedDetails;

    /**
     * Дата и время создания записи.
     */
    @Column(name = "created_timestamp")
    @CreatedDate
    Instant createdTimestamp;
}
