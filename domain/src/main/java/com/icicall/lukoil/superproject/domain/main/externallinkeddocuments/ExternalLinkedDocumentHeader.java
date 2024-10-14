package com.icicall.lukoil.superproject.domain.main.externallinkeddocuments;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Заголовки данных о последующих документов.
 */
@Entity
@Table(name = "external_linked_document_headers")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ExternalLinkedDocumentHeader {

    private static final int DEFAULT_BATCH_SIZE = 20;

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * GUID сообщения.
     */
    @Column(name = "message_guid", nullable = false)
    @NotBlank
    String messageGuid;

    /**
     * Метка времени отправки сообщения.
     */
    @Column(name = "message_timestamp", nullable = false)
    @NotBlank
    Instant messageTimestamp;

    /**
     * GUID сообщения запроса.
     */
    @Column(name = "message_request_guid")
    String messageRequestGuid;

    /**
     * Метка времени отправки сообщения запроса.
     */
    @Column(name = "message_request_timestamp")
    Instant messageRequestTimestamp;

    /**
     * ID документа (СУПер-Т), для которого передается поток.
     */
    @Column(name = "previous_document_id", columnDefinition = "uuid", nullable = false)
    @NotNull
    UUID previousDocumentId;

    /**
     * Тип документа, для которого передается поток.
     */
    @Column(name = "previous_document_type", nullable = false)
    @NotBlank
    String previousDocumentType;

    /**
     * Система получатель.
     */
    @Column(name = "system_receiver", nullable = false)
    @NotBlank
    String systemReceiver;

    /**
     * Система отправитель.
     */
    @Column(name = "system_sender", nullable = false)
    @NotBlank
    String systemSender;

    /**
     * Массив последующих документов.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "externalLinkedDocumentHeader", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<ExternalLinkedDocument> externalLinkedDocuments = new ArrayList<>();

    public void setExternalLinkedDocuments(Collection<ExternalLinkedDocument> linkedDocuments) {
        this.externalLinkedDocuments.clear();

        if (linkedDocuments != null) {
            linkedDocuments.forEach(p -> p.setExternalLinkedDocumentHeader(this));
            this.externalLinkedDocuments.addAll(linkedDocuments);
        }
    }
}
