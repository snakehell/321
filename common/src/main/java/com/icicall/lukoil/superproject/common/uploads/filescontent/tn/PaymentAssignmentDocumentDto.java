package com.icicall.lukoil.superproject.common.uploads.filescontent.tn;

import com.icicall.lukoil.superproject.common.uploads.TemplateField;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Заказ на транспорт.
 * Содержит стоимость поставки и тариф по каждой транспортной услуге для каждого исполнителя (ОАО МН) на маршруте.
 */
@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldNameConstants
public class PaymentAssignmentDocumentDto implements UploadDocumentContentDto {
    /**
     * ID.
     */
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Номер строки в файле.
     */
    Integer lineNumber;

    /**
     * Статус обработки.
     */
    Status processingStatus;

    /**
     * Время обработки.
     */
    LocalDateTime processingTimestamp;

    /**
     * Описание результата обработки.
     */
    String processingDescription;

    /**
     * ID заказа.
     * Поле ORDERID.
     */
    @TemplateField(Fields.orderId)
    String orderId;

    /**
     * ID типа документа.
     * Поле TYPEDOCID.
     */
    @TemplateField(Fields.documentTypeId)
    String documentTypeId;

    /**
     * Тип документа.
     * Поле TYPEDOC.
     */
    @TemplateField(Fields.documentType)
    String documentType;

    /**
     * Поле с текстом документа.
     * Поле DOCUMENT.
     */
    @TemplateField(Fields.documentField)
    String documentField;

    /**
     * Дата создания.
     * Поле CREADATE.
     */
    @TemplateField(Fields.createDate)
    String createDate;

    /**
     * Дата изменения.
     * Поле MODIDATE.
     */
    @TemplateField(Fields.changeDate)
    String changeDate;

    /**
     * Код задания на платеж.
     * Поле ZPCODE.
     */
    @TemplateField(Fields.paymentAssignmentCode)
    String paymentAssignmentCode;

    /**
     * Номер задания на платеж.
     * Поле ZPPAYNUM.
     */
    @TemplateField(Fields.paymentAssignmentNumber)
    String paymentAssignmentNumber;

    /**
     * Порядковый номер ЗП.
     * Поле ZPORDNUM.
     */
    @TemplateField(Fields.paymentAssignmentOrderNumber)
    String paymentAssignmentOrderNumber;

    @TemplateField(Fields.text)
    String text;

    public PaymentAssignmentDocumentDto(String orderId) {
        this.orderId = orderId;
    }
}
