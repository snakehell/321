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
 * Удаление заказа.
 * Содержит текст документа «Удаление заказа».
 */
@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldNameConstants
public class OrderRemovalDocumentDto implements UploadDocumentContentDto {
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
     * Номер.
     */
    @TemplateField(Fields.number)
    String number;

    /**
     * Текст документа.
     * Данные txt.
     */
    @TemplateField(Fields.text)
    String text;
}
