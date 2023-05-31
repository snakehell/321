package com.icicall.lukoil.superproject.domain.main.uploads.filescontent;

import com.icicall.lukoil.superproject.domain.main.uploads.ProcessingStatus;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentEvent;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.DiscriminatorColumn;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import javax.xml.bind.annotation.XmlTransient;
import java.util.UUID;

@Entity
@Table(name = "upload_document_contents")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "type")
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class UploadDocumentContent {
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
     * Номер строки в файле.
     */
    @Column(name = "line_number")
    @EqualsAndHashCode.Include
    Integer lineNumber;

    /**
     * Статус обработки записи.
     */
    @Embedded
    @XmlTransient
    ProcessingStatus processingStatus;
}
