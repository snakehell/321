package com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment;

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
 * Данные по миграции актов слива/погрузки из пунктов перевалки/терминалов.
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldNameConstants
public class TransshipmentActUploadDto implements UploadDocumentContentDto {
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
     * Номер документа отгрузки.
     */
    @TemplateField(Fields.waybillNumber)
    String waybillNumber;

    /**
     * Номер ТС (RC) отгрузки.
     */
    @TemplateField(Fields.vehicleNumber)
    String vehicleNumber;

    /**
     * Отгружено, т.
     */
    @TemplateField(value = Fields.shipmentAmount, required = false)
    String shipmentAmount;

    /**
     * Дата отгрузки.
     */
    @TemplateField(Fields.shipmentDate)
    String shipmentDate;

    /**
     * Номер акта слива (приемного акта).
     */
    @TemplateField(value = Fields.drainActNumber, required = false)
    String drainActNumber;

    /**
     * Слито, т.
     */
    @TemplateField(value = Fields.drainAmount, required = false)
    String drainAmount;

    /**
     * Дата акта слива (приемного акта).
     */
    @TemplateField(Fields.drainActDate)
    String drainActDate;

    /**
     * Вид ТС слива.
     */
    @TemplateField(value = Fields.drainVehicleType, required = false)
    String drainVehicleType;

    /**
     * Номер ТС погрузки / наименование танкера, в скобках номер коносамента.
     */
    @TemplateField(value = Fields.loadingVehicleNumber, required = false)
    String loadingVehicleNumber;

    /**
     * Вид ТС погрузки.
     */
    @TemplateField(value = Fields.loadingVehicleType, required = false)
    String loadingVehicleType;

    /**
     * Номер документа погрузки (коносамента).
     */
    @TemplateField(value = Fields.loadingActNumber, required = false)
    String loadingActNumber;

    /**
     * Погружено, т.
     */
    @TemplateField(value = Fields.loadingAmount, required = false)
    String loadingAmount;

    /**
     * Полный вес погрузки.
     */
    @TemplateField(value = Fields.loadingAmountTotal, required = false)
    String loadingAmountTotal;

    /**
     * Дата акта погрузки (коносамета).
     */
    @TemplateField(value = Fields.loadingActDate, required = false)
    String loadingActDate;

    /**
     * Распределять все погружаемое кол-во относительно слива.
     * Если погружаемое кол-во меньше слива разница, уйдет в потери.
     */
    @TemplateField(value = Fields.lossesExist, required = false)
    String lossesExist;

    /**
     * Номер погрузочной инструкции.
     */
    @TemplateField(value = Fields.loadingInstruction, required = false)
    String loadingInstruction;

    /**
     * Дата погрузочной инструкции.
     */
    @TemplateField(value = Fields.loadingInstructionDate, required = false)
    String loadingInstructionDate;

    /**
     * Номер грузовой таможенной декларации.
     */
    @TemplateField(value = Fields.customsCargoDeclaration, required = false)
    String customsCargoDeclaration;

    /**
     * Отчет инспектора.
     */
    @TemplateField(value = Fields.inspectorReport, required = false)
    String inspectorReport;

    /**
     * Порт отправления.
     */
    @TemplateField(value = Fields.departurePortCode, required = false)
    String departurePortCode;

    /**
     * Порт назначения.
     */
    @TemplateField(value = Fields.destinationPortCode, required = false)
    String destinationPortCode;

    /**
     * Код КССС материала.
     */
    @TemplateField(value = Fields.materialCode, required = false)
    String materialCode;

    /**
     * Код КССС владельца ресурса.
     */
    @TemplateField(value = Fields.resourceOwnerCode, required = false)
    String resourceOwnerCode;

    /**
     * Порядковый номер транспортного плеча.
     */
    @TemplateField(value = Fields.transportLeg, required = false)
    String transportLeg;

    /**
     * Операция.
     */
    @TemplateField(value = Fields.operation, required = false)
    String operation;

    /**
     * Идентификатор документа отгрузки (ИСУ Поставки).
     */
    @TemplateField(value = Fields.shipmentCode, required = false)
    String shipmentCode;

    /**
     * Номер МП.
     */
    @TemplateField(value = Fields.routeTelegram, required = false)
    String routeTelegram;

    /**
     * Узел перевалки.
     */
    @TemplateField(value = Fields.transshipmentPointCode, required = false)
    String transshipmentPointCode;

    /**
     * Вид транспорта.
     */
    @TemplateField(value = Fields.shipmentConditionCode, required = false)
    String shipmentConditionCode;

    /**
     * Единица измерения.
     */
    @TemplateField(value = Fields.uomCode, required = false)
    String uomCode;
}
