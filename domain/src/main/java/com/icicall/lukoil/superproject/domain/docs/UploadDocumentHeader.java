package com.icicall.lukoil.superproject.domain.docs;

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

@Entity
@Table(name = "upload_document_headers")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@EntityListeners(AuditingEntityListener.class)
public class UploadDocumentHeader {

    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    @Column(name = "file_name", nullable = false)
    @NotBlank
    String fileName;

    @Column(name = "content_type")
    String contentType;

    @Column(name = "description")
    String description;

    @Column(name = "entity_id", columnDefinition = "uuid")
    UUID entityId;

    @Column(name = "source")
    String source;

    @Column(name = "username")
    String username;

    @Column(name = "created_date", updatable = false)
    @CreatedDate
    Instant createdDate;
}
