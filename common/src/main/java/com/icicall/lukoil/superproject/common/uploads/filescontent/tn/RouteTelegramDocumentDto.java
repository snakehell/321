package com.icicall.lukoil.superproject.common.uploads.filescontent.tn;

import com.icicall.lukoil.superproject.common.uploads.FieldType;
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
 * Маршрутное поручение.
 * Содержит текст документа «Маршрутное поручение» в формате ASCII и атрибуты документа.
 */
@Data
@NoArgsConstructor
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
     * Поле с текстом документа.
     * Поле DOCUMENT.
     */
    @TemplateField(Fields.documentField)
    String documentField;

    /**
     * Текст документа.
     * Данные FPT.
     */
    @TemplateField(Fields.text)
    String text;

    /**
     * Дата создания.
     * Поле CREADATE.
     */
    @TemplateField(value = Fields.createDate, type = FieldType.LOCAL_DATE)
    String createDate;

    /**
     * Дата изменения.
     * Поле MODIDATE.
     */
    @TemplateField(value = Fields.changeDate, type = FieldType.LOCAL_DATE)
    String changeDate;

    public RouteTelegramDocumentDto(String orderId) {
        this.orderId = orderId;
    }
}
