package com.icicall.lukoil.superproject.domain.main.uploads.mail;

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
import java.time.Instant;
import java.util.UUID;

/**
 * Вложенные файлы в почтовые сообщения.
 */
@Entity
@Table(name = "upload_message_attachments")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@EntityListeners(AuditingEntityListener.class)
public class Attachment {

    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * "Message-ID" header field.
     */
    @Column(name = "file_name", nullable = false)
    @NotBlank
    String fileName;

    /**
     * "Content-Type" header field.
     */
    @Column(name = "content_type")
    String contentType;

    /**
     * Size of the content of this message in bytes.
     */
    @Column(name = "size")
    Integer size;

    @Column(name = "upload_document_header_id", columnDefinition = "uuid")
    UUID uploadDocumentHeaderId;

    @Column(name = "created_timestamp", updatable = false)
    @CreatedDate
    Instant createdTimestamp;
}
