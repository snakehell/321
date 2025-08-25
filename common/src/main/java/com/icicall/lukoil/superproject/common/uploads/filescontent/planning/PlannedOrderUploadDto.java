package com.icicall.lukoil.superproject.common.uploads.filescontent.planning;

import com.icicall.lukoil.superproject.common.uploads.TemplateField;
import com.icicall.lukoil.superproject.common.uploads.filescontent.AbstractUploadDocumentContentDto;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import lombok.experimental.FieldNameConstants;

/**
 * Данные долгосрочной плановой заявки.
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@FieldNameConstants
public class PlannedOrderUploadDto extends AbstractUploadDocumentContentDto {
    /**
     * Тип периода планирования.
     */
    @TemplateField(value = Fields.planningPeriodType)
    String planningPeriodType;

    /**
     * Код КССС материала.
     */
    @TemplateField(value = Fields.productCode)
    String productCode;

    /**
     * Код КССС производителя.
     */
    @TemplateField(value = Fields.producerCode)
    String producerCode;

    /**
     * Код КССС пункта отправления (транспортного узла).
     */
    @TemplateField(value = Fields.departurePointCode)
    String departurePointCode;

    /**
     * Код КССС района сбыта.
     */
    @TemplateField(value = Fields.salesPlaceCode)
    String salesPlaceCode;

    /**
     * Данные по направлению района сбыта/типу элемента.
     */
    @TemplateField(Fields.group)
    String group;

    /**
     * Наименование данных строки.
     */
    @TemplateField(Fields.name)
    String name;

    /**
     * Количество в 1-м интервале планирования, тыс.тонн.
     */
    @TemplateField(value = Fields.amount1)
    String amount1;

    /**
     * Количество во 2-м интервале планирования, тыс.тонн.
     */
    @TemplateField(value = Fields.amount2)
    String amount2;

    /**
     * Количество в 3-м интервале планирования, тыс.тонн.
     */
    @TemplateField(value = Fields.amount3)
    String amount3;

    /**
     * Количество в 4-м интервале планирования, тыс.тонн.
     */
    @TemplateField(value = Fields.amount4)
    String amount4;
}
