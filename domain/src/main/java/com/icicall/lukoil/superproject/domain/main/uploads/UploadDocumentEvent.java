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
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

/**
 * События загрузки файлов.
 */
@Entity
@Table(name = "upload_document_events")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@EntityListeners(AuditingEntityListener.class)
public class UploadDocumentEvent {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Наименование загруженного файла.
     */
    @Column(name = "file_name", nullable = false)
    @NotBlank
    String fileName;

    /**
     * Тип содержимого.
     */
    @Column(name = "content_type")
    String contentType;

    /**
     * Размер.
     */
    @Column(name = "size")
    Long size;

    /**
     * Описание.
     */
    @Column(name = "description")
    String description;

    /**
     * Тип данных.
     */
    @Column(name = "data_type")
    @Enumerated(EnumType.STRING)
    DataType dataType;

    /**
     * Статус загрузки/обработки.
     */
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    Status status;

    /**
     * Источник загрузки (тип).
     */
    @Column(name = "source", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    Source source;

    /**
     * Источник загрузки (хост).
     */
    @Column(name = "source_host")
    String sourceHost;

    /**
     * Дата/время возникновения события (для источника загрузки).
     */
    @Column(name = "occurrence_timestamp", nullable = false)
    @NotNull
    Instant occurrenceTimestamp;

    /**
     * Дата/время создания события.
     */
    @Column(name = "created_timestamp", updatable = false)
    @CreatedDate
    Instant createdTimestamp;

    /**
     * Пользователь, загрузивший файл.
     */
    @Column(name = "upload_username")
    String uploadUsername;

    /**
     * Дата/время загрузки файла.
     */
    @Column(name = "upload_timestamp")
    Instant uploadTimestamp;

    /**
     * Пользователь, обработавший файл.
     */
    @Column(name = "processed_username")
    String processedUsername;

    /**
     * Дата/время обработки файла.
     */
    @Column(name = "processed_timestamp")
    Instant processedTimestamp;

    /**
     * ID заголовка сохраненного файла (бд docs).
     */
    @Column(name = "upload_document_header_id", columnDefinition = "uuid")
    UUID uploadDocumentHeaderId;

    /**
     * Признак исключения из обработки.
     */
    @Column(name = "suspended", nullable = false)
    boolean suspended = false;

    /**
     * Статус загрузки/обработки.
     */
    public enum Status {
        /**
         * Ошибка разбора.
         */
        PARSING_ERROR,
        /**
         * Файл разобран.
         */
        PARSED,
        /**
         * Ошибка загрузки.
         */
        PROCESSING_ERROR,
        /**
         * Файл загружен.
         */
        SUCCESS,
        /**
         * Системная ошибка.
         */
        SYS_ERROR
    }

    /**
     * Источник загрузки.
     */
    public enum Source {
        /**
         * Ручная загрузка.
         */
        MANUAL_LOAD,
        /**
         * Загрузка из стороннего ресурса.
         */
        OUTSIDE_LOAD
    }
}
