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

    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    @Column(name = "file_name", nullable = false)
    @NotBlank
    String fileName;

    @Column(name = "content_type")
    String contentType;

    @Column(name = "size")
    Long size;

    @Column(name = "description")
    String description;

    @Column(name = "data_type")
    @Enumerated(EnumType.STRING)
    DataType dataType;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    Status status;

    @Column(name = "source", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    Source source;

    @Column(name = "created_timestamp", updatable = false)
    @CreatedDate
    Instant createdTimestamp;

    @Column(name = "upload_username")
    String uploadUsername;

    @Column(name = "upload_timestamp")
    Instant uploadTimestamp;

    @Column(name = "processed_username")
    String processedUsername;

    @Column(name = "processed_timestamp")
    Instant processedTimestamp;

    @Column(name = "upload_document_header_id", columnDefinition = "uuid")
    UUID uploadDocumentHeaderId;

    public enum Status {
        PARSING_ERROR,
        PROCESSING_ERROR,
        SUCCESS
    }

    public enum Source {
        MANUAL_LOAD,
        OUTSIDE_LOAD
    }
}
