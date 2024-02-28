package com.icicall.lukoil.superproject.common.uploads.filescontent.tn;

import com.icicall.lukoil.superproject.common.uploads.FieldType;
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
 * Справка по поставке нефтепродуктов в пункты назначения по МП.
 * Содержит сводку с актами слива из трубы в конечных пунктах транспортировки.
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldNameConstants
public class RouteTelegramReceiptDto implements UploadDocumentContentDto {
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
     * НПЗ-производитель.
     * Поле НП_НПЗ.
     */
    @TemplateField(Fields.producer)
    String producer;

    /**
     * Пункт отправления.
     * Поле НП_П_Псп.
     */
    @TemplateField(Fields.departurePoint)
    String departurePoint;

    /**
     * Пункт назначения.
     * Поле НП_С_ПСП.
     */
    @TemplateField(Fields.destinationPoint)
    String destinationPoint;

    /**
     * Номер МП.
     * Поле НП_Номер_МП.
     */
    @TemplateField(Fields.routeTelegram)
    String routeTelegram;

    /**
     * Номер акта.
     * Поле НП_Номер_акта.
     */
    @TemplateField(Fields.receiptActNumber)
    String receiptActNumber;

    /**
     * Дата акта.
     * Поле НП_Дата_акта.
     */
    @TemplateField(value = Fields.receiptActDate, type = FieldType.LOCAL_DATE)
    String receiptActDate;

    /**
     * Марка НП.
     * Поле НП_Нефтепродукт.
     */
    @TemplateField(Fields.materialTechnicalResource)
    String materialTechnicalResource;

    /**
     * Сдано в Пункте назначения (Масса, кг).
     * Поле НП_Масса_Акт.
     */
    @TemplateField(Fields.value)
    String value;

    /**
     * Грузоотправитель.
     * Поле НП_Гро.
     */
    @TemplateField(Fields.consignor)
    String consignor;

    /**
     * Дата отчета.
     * Поле в заголовочной части.
     */
    @TemplateField(value = Fields.reportDate, type = FieldType.LOCAL_DATE)
    String reportDate;
}
