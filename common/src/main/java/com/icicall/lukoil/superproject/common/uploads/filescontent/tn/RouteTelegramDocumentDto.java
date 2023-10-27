package com.icicall.lukoil.superproject.common.uploads.filescontent.tn;

import com.icicall.lukoil.superproject.common.uploads.TemplateField;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Заказ на транспорт.
 * Содержит стоимость поставки и тариф по каждой транспортной услуге для каждого исполнителя (ОАО МН) на маршруте.
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldNameConstants
public class RouteTelegramDocumentDto implements UploadDocumentContentDto {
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
     * Текст документа.
     * Поле DOCUMENT.
     */
    @TemplateField(Fields.text)
    String text;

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
}
