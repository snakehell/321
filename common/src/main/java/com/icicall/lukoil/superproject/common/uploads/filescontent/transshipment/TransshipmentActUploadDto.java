package com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment;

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
    @TemplateField(value = Fields.shipmentAmount)
    String shipmentAmount;

    /**
     * Дата отгрузки.
     */
    @TemplateField(value = Fields.shipmentDate, type = FieldType.LOCAL_DATE)
    String shipmentDate;

    /**
     * Вид транспорта.
     */
    @TemplateField(value = Fields.shipmentConditionCode)
    String shipmentConditionCode;

    /**
     * Номер акта слива (приемного акта).
     */
    @TemplateField(value = Fields.drainActNumber)
    String drainActNumber;

    /**
     * Слито, т.
     */
    @TemplateField(value = Fields.drainAmount)
    String drainAmount;

    /**
     * Дата акта слива (приемного акта).
     */
    @TemplateField(value = Fields.drainActDate, type = FieldType.LOCAL_DATE)
    String drainActDate;

    /**
     * Вид ТС слива.
     */
    @TemplateField(value = Fields.drainVehicleType)
    String drainVehicleType;

    /**
     * Условие отгрузки приемного акта.
     */
    @TemplateField(value = Fields.drainShipmentConditionCode)
    String drainShipmentConditionCode;

    /**
     * Номер ТС погрузки / наименование танкера, в скобках номер коносамента.
     */
    @TemplateField(value = Fields.loadingVehicleNumber)
    String loadingVehicleNumber;

    /**
     * Вид ТС погрузки.
     */
    @TemplateField(value = Fields.loadingVehicleType)
    String loadingVehicleType;

    /**
     * Номер документа погрузки (коносамента).
     */
    @TemplateField(value = Fields.loadingActNumber)
    String loadingActNumber;

    /**
     * Погружено, т.
     */
    @TemplateField(value = Fields.loadingAmount)
    String loadingAmount;

    /**
     * Полный вес погрузки.
     */
    @TemplateField(value = Fields.loadingAmountTotal)
    String loadingAmountTotal;

    /**
     * Дата акта погрузки (коносамета).
     */
    @TemplateField(value = Fields.loadingActDate, type = FieldType.LOCAL_DATE)
    String loadingActDate;

    /**
     * Условие отгрузки акта погрузки.
     */
    @TemplateField(value = Fields.loadingShipmentConditionCode)
    String loadingShipmentConditionCode;

    /**
     * Данные документа погрузки (коносамента).
     */
    @TemplateField(value = Fields.loadingActNumberData)
    String loadingActNumberData;

    /**
     * Распределять все погружаемое кол-во относительно слива.
     * Если погружаемое кол-во меньше слива разница, уйдет в потери.
     */
    @TemplateField(value = Fields.lossesExist)
    String lossesExist;

    /**
     * Номер погрузочной инструкции.
     */
    @TemplateField(value = Fields.loadingInstruction)
    String loadingInstruction;

    /**
     * Дата погрузочной инструкции.
     */
    @TemplateField(value = Fields.loadingInstructionDate, type = FieldType.LOCAL_DATE)
    String loadingInstructionDate;

    /**
     * Номер грузовой таможенной декларации.
     */
    @TemplateField(value = Fields.customsCargoDeclaration)
    String customsCargoDeclaration;

    /**
     * Отчет инспектора.
     */
    @TemplateField(value = Fields.inspectorReport)
    String inspectorReport;

    /**
     * Cargo manifest (дата штампа).
     */
    @TemplateField(value = Fields.cargoManifestStampDate, type = FieldType.LOCAL_DATE)
    String cargoManifestStampDate;

    /**
     * Номер контейнера (погрузка).
     */
    @TemplateField(value = Fields.loadingContainerNumber)
    String loadingContainerNumber;

    /**
     * Порт отправления.
     */
    @TemplateField(value = Fields.departurePortCode)
    String departurePortCode;

    /**
     * Порт назначения.
     */
    @TemplateField(value = Fields.destinationPortCode)
    String destinationPortCode;

    /**
     * Код КССС материала.
     */
    @TemplateField(value = Fields.materialCode)
    String materialCode;

    /**
     * Код КССС владельца ресурса.
     */
    @TemplateField(value = Fields.resourceOwnerCode)
    String resourceOwnerCode;

    /**
     * Порядковый номер транспортного плеча.
     */
    @TemplateField(value = Fields.transportLeg)
    String transportLeg;

    /**
     * Операция.
     */
    @TemplateField(value = Fields.operation)
    String operation;

    /**
     * Идентификатор документа отгрузки (ИСУ Поставки).
     */
    @TemplateField(value = Fields.shipmentCode)
    String shipmentCode;

    /**
     * Номер МП.
     */
    @TemplateField(value = Fields.routeTelegram)
    String routeTelegram;

    /**
     * Узел перевалки.
     */
    @TemplateField(value = Fields.transshipmentPointCode)
    String transshipmentPointCode;

    /**
     * Единица измерения.
     */
    @TemplateField(value = Fields.uomCode)
    String uomCode;

    /**
     * Подобрать отгрузки по FIFO.
     */
    @TemplateField(Fields.enabledFifo)
    String enabledFifo;
}
