package com.icicall.lukoil.superproject.domain.main.externallinkeddocuments;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "external_linked_documents")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ExternalLinkedDocument {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Документ.
     */
    @ManyToOne
    @JoinColumn(name = "external_linked_document_header_id", nullable = false)
    @NotNull
    ExternalLinkedDocumentHeader externalLinkedDocumentHeader;

    /**
     * Системный номер документа (SAP S/4), для которого передается поток.
     */
    @Column(name = "previous_document_number", nullable = false)
    @NotBlank
    String previousDocumentNumber;

    /**
     * Системный номер документа (SAP S/4).
     */
    @Column(name = "document_number", nullable = false)
    @NotBlank
    String documentNumber;

    /**
     * Системный номер позиции документа (SAP S/4).
     */
    @Column(name = "document_position_number")
    String documentPositionNumber;

    /**
     * ID последующего документа (СУПер-Т).
     */
    @Column(name = "document_id")
    String documentId;

    /**
     * Внешний номер документа.
     */
    @Column(name = "document_external_number", nullable = false)
    @NotBlank
    String documentExternalNumber;

    /**
     * Тип документа.
     */
    @Column(name = "document_type_code", nullable = false)
    @NotBlank
    String documentTypeCode;

    /**
     * Дата документа.
     */
    @Column(name = "document_date")
    LocalDate documentDate;

    /**
     * Дата ввода документа.
     */
    @Column(name = "document_creation_date", nullable = false)
    @NotNull
    LocalDate documentCreationDate;

    /**
     * ФИО пользователя, создавшего документ.
     */
    @Column(name = "document_author", nullable = false)
    @NotBlank
    String documentAuthor;
}
