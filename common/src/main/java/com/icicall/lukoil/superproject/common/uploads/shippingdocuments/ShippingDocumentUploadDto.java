package com.icicall.lukoil.superproject.common.uploads.shippingdocuments;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Данные по загрузке комплекта документов на транспортировку.
 */
@Data
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
public class ShippingDocumentUploadDto implements Identifiable<UUID> {
    /**
     * ID.
     */
    @EqualsAndHashCode.Include
    UUID id;

    /**
     * Номер ЗП (ТН передает документы с указанием номера ЗП).
     */
    String paymentAssignmentNumber;

    /**
     * Признак передачи текстов ЗП.
     */
    boolean paymentAssignmentTextSent;

    /**
     * Признак передачи текстов МП.
     */
    boolean routeTelegramTextSent;

    /**
     * Признак передачи ЗП (интеграция).
     */
    boolean paymentAssignmentIntegrationRequestSent;

    /**
     * Признак передачи МП (интеграция).
     */
    boolean routeTelegramIntegrationRequestSent;

    /**
     * Стадия обработки.
     */
    List<DataTypeProcessingDto> uploadProcess = new ArrayList<>();

    public ShippingDocumentUploadDto(String paymentAssignmentNumber) {
        this.paymentAssignmentNumber = paymentAssignmentNumber;
        id = UUID.randomUUID();
    }
}
