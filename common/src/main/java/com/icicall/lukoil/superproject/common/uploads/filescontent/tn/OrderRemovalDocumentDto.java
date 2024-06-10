package com.icicall.lukoil.superproject.common.uploads.filescontent.tn;

import com.icicall.lukoil.superproject.common.uploads.TemplateField;
import com.icicall.lukoil.superproject.common.uploads.filescontent.AbstractUploadDocumentContentDto;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.FieldNameConstants;

/**
 * Удаление заказа.
 * Содержит текст документа «Удаление заказа».
 */
@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@FieldNameConstants
public class OrderRemovalDocumentDto extends AbstractUploadDocumentContentDto {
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
