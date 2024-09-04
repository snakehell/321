package com.icicall.lukoil.superproject.domain.main.uploads.stages;

import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentEvent;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

/**
 * Стадии загрузки файлов.
 */
@Entity
@Table(name = "upload_document_stages")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UploadDocumentStage {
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
    @ManyToOne
    @JoinColumn(name = "upload_document_event_id", nullable = false)
    @NotNull
    UploadDocumentEvent uploadDocumentEvent;

    /**
     * Стадия обработки.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    @NotNull
    Type type;

    /**
     * Статус обработки.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @NotNull
    Status status;

    /**
     * Дата и время начала стадии загрузки.
     */
    @Column(name = "start_timestamp", nullable = false)
    @NotNull
    Instant startTimestamp;

    /**
     * Дата и время начала окончания загрузки.
     */
    @Column(name = "end_timestamp")
    Instant endTimestamp;

    /**
     * Описание результата обработки.
     */
    @Column(name = "description")
    String description;

    /**
     * Информация о выполнении стадии в сериализованном виде (JSON).
     */
    @Column(name = "serialized_details")
    String serializedDetails;

    /**
     * Дата и время создания записи.
     */
    @Column(name = "created_timestamp", updatable = false)
    @CreatedDate
    Instant createdTimestamp;

    /**
     * Дата и время последнего изменения записи.
     */
    @Column(name = "modified_timestamp")
    @LastModifiedDate
    Instant modifiedTimestamp;

    public enum Type {
        /**
         * Разбор файла.
         */
        PARSING,

        /**
         * Обработка данных.
         */
        PROCESSING,

        /**
         * Сохранение данных.
         */
        SAVING
    }

    public enum Status {
        /**
         * Ошибка выполнения стадии загрузки.
         */
        FAILURE,

        /**
         * Стадия загрузки выполнена с ошибками (успешно обработана часть данных).
         */
        PARTIALLY_SUCCESS,

        /**
         * Стадия загрузки выполнена успешно.
         */
        SUCCESS
    }
}
