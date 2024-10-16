package com.icicall.lukoil.superproject.domain.main.shippingdocuments;

import com.icicall.lukoil.superproject.domain.main.converters.DataTypeProcessingListConverter;
import com.icicall.lukoil.superproject.domain.main.enums.UploadDocumentEventSource;
import com.icicall.lukoil.superproject.domain.main.uploads.DataType;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Данные по загрузке комплекта документов на транспортировку.
 */
@Entity
@Table(name = "shipping_document_uploads")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ShippingDocumentUpload {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Номер ЗП (ТН передает документы с указанием номера ЗП).
     */
    @Column(name = "payment_assignment_number", nullable = false)
    @NotBlank
    String paymentAssignmentNumber;

    /**
     * Признак передачи текстов ЗП.
     */
    @Column(name = "payment_assignment_text_sent", nullable = false)
    boolean paymentAssignmentTextSent = false;

    /**
     * Признак передачи текстов МП.
     */
    @Column(name = "route_telegram_text_sent", nullable = false)
    boolean routeTelegramTextSent = false;

    /**
     * Признак передачи текстов Доп.МП.
     */
    @Column(name = "route_telegram_correction_text_sent", nullable = false)
    boolean routeTelegramCorrectionTextSent = false;

    /**
     * Признак передачи ЗП (интеграция).
     */
    @Column(name = "payment_assignment_integration_request_sent", nullable = false)
    boolean paymentAssignmentIntegrationRequestSent = false;

    /**
     * Признак передачи МП (интеграция).
     */
    @Column(name = "route_telegram_integration_request_sent", nullable = false)
    boolean routeTelegramIntegrationRequestSent = false;

    /**
     * Процесс обработки.
     */
    @Column(name = "upload_process")
    @Convert(converter = DataTypeProcessingListConverter.class)
    @NotNull
    List<DataTypeProcessing> uploadProcess = new ArrayList<>();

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

    @Data
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class DataTypeProcessing {
        DataType dataType;
        Instant processedTimestamp;
        Integer contentHash;
        Integer additionalContentHash;
        boolean processed;
        UUID uploadDocumentEventId;
        UploadDocumentEventSource source;
    }
}
