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
 * Удаление заказа, задания на платеж.
 * Содержит тексты документов «Удаление заказа», «Удаление задания на платеж».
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
