package com.icicall.lukoil.superproject.common.uploads.filescontent.tn;

import com.icicall.lukoil.superproject.common.uploads.FieldType;
import com.icicall.lukoil.superproject.common.uploads.TemplateField;
import com.icicall.lukoil.superproject.common.uploads.filescontent.AbstractUploadDocumentContentDto;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import lombok.experimental.FieldNameConstants;

/**
 * Сверка МП.
 * Содержит данные по заявленным и отгруженным объемам МП накопленным итогом на дату.
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@FieldNameConstants
public class RouteTelegramReconciliationDto extends AbstractUploadDocumentContentDto {
    /**
     * Дата отчета.
     * Поле в заголовочной части.
     */
    @TemplateField(value = Fields.reportDate, type = FieldType.LOCAL_DATE)
    String reportDate;

    /**
     * Производитель.
     * Поле Произ/НП_НПЗ.
     */
    @TemplateField(Fields.producer)
    String producer;

    /**
     * Номер МП.
     * Поле Номер_МП/НП_Номер_МП.
     */
    @TemplateField(Fields.routeTelegram)
    String routeTelegram;

    /**
     * Статус МП.
     * Поле Сост_МП/ЗП.
     */
    @TemplateField(Fields.routeTelegramStatus)
    String routeTelegramStatus;

    /**
     * Дата МП.
     * Поле ДТ_Созд_МП.
     */
    @TemplateField(value = Fields.routeTelegramDate, type = FieldType.LOCAL_DATE)
    String routeTelegramDate;

    /**
     * Оформленный объем МП.
     * Поле С_Оф_МП.
     */
    @TemplateField(Fields.allocatedMass)
    String allocatedMass;

    /**
     * Отгруженный объем МП.
     * Поле С_Факт_МП/НП_Масса_Акт.
     */
    @TemplateField(Fields.actualMass)
    String actualMass;

    /**
     * Номер акта приема.
     * Поле НП_Номер_акта.
     */
    @TemplateField(Fields.receiptActNumber)
    String receiptActNumber;

    /**
     * Дата акта приема.
     * Поле НП_Дата_акта.
     */
    @TemplateField(value = Fields.receiptActDate, type = FieldType.LOCAL_DATE)
    String receiptActDate;

    /**
     * Остаток.
     * Поле С_Ост.
     */
    @TemplateField(Fields.remain)
    String remain;

    /**
     * Тип груза.
     * Константа, зависящая от загружаемого файла.
     */
    @TemplateField(Fields.cargoType)
    String cargoType;
}
