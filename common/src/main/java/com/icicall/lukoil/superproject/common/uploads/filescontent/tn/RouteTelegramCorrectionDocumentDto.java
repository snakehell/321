package com.icicall.lukoil.superproject.common.uploads.filescontent.tn;

import com.icicall.lukoil.superproject.common.uploads.FieldType;
import com.icicall.lukoil.superproject.common.uploads.TemplateField;
import com.icicall.lukoil.superproject.common.uploads.filescontent.AbstractUploadDocumentContentDto;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.FieldNameConstants;

/**
 * Доп. МП.
 * Содержит текст документа «Доп. МП».
 */
@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@FieldNameConstants
public class RouteTelegramCorrectionDocumentDto extends AbstractUploadDocumentContentDto {
    /**
     * Номер.
     */
    @TemplateField(Fields.number)
    String number;

    /**
     * Дата создания.
     */
    @TemplateField(value = Fields.createDate, type = FieldType.LOCAL_DATE)
    String createDate;

    /**
     * Текст документа.
     * Данные txt.
     */
    @TemplateField(Fields.text)
    String text;
}
