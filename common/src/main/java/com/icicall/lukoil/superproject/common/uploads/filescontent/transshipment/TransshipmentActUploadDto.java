package com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment;

import com.icicall.lukoil.superproject.common.uploads.FieldType;
import com.icicall.lukoil.superproject.common.uploads.TemplateField;
import com.icicall.lukoil.superproject.common.uploads.filescontent.AbstractUploadDocumentContentDto;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import lombok.experimental.FieldNameConstants;

import java.util.Objects;

/**
 * Данные по миграции актов слива/погрузки из пунктов перевалки/терминалов.
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@FieldNameConstants
public class TransshipmentActUploadDto extends AbstractUploadDocumentContentDto {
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
     * Верхний предел даты слива (приемного акта) для поиска существующего акта.
     */
    @TemplateField(value = Fields.drainTillDate, type = FieldType.LOCAL_DATE)
    String drainTillDate;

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
     * Порт назначения (наименование).
     */
    @TemplateField(value = Fields.destinationPortCode)
    String destinationPortCode;

    /**
     * Код пункта назначения (knote).
     */
    @TemplateField(value = Fields.destinationPointKnote)
    String destinationPointKnote;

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

    /**
     * Разрешение на изменение актов приема (по умолчанию разрешено).
     */
    @TemplateField(Fields.enabledDrainActUpdates)
    String enabledDrainActUpdates;

    /**
     * Разрешение на изменение актов отгрузки (по умолчанию разрешено).
     */
    @TemplateField(Fields.enabledLoadingActUpdates)
    String enabledLoadingActUpdates;

    /**
     * Признак слива заводской отгрузки в полном объеме.
     */
    @TemplateField(Fields.enabledFullDrain)
    String enabledFullDrain;

    /**
     * Признак активности проверки пункта назначения актов отгрузки.
     */
    @TemplateField(Fields.enabledDestinationPointCheck)
    String enabledDestinationPointCheck;

    /**
     * Проверяет все поля объекта, за исключением полей родителя (в т.ч. id),
     * при необходимости сравнить по id, необходимо использовать equals.
      */
    public boolean isDuplicate(TransshipmentActUploadDto act) {
        return Objects.equals(waybillNumber, act.getWaybillNumber())
                && Objects.equals(vehicleNumber, act.getVehicleNumber())
                && Objects.equals(shipmentAmount, act.getShipmentAmount())
                && Objects.equals(shipmentDate, act.getShipmentDate())
                && Objects.equals(shipmentConditionCode, act.getShipmentConditionCode())
                && Objects.equals(drainActNumber, act.getDrainActNumber())
                && Objects.equals(drainAmount, act.getDrainAmount())
                && Objects.equals(drainActDate, act.getDrainActDate())
                && Objects.equals(drainVehicleType, act.getDrainVehicleType())
                && Objects.equals(drainShipmentConditionCode, act.getDrainShipmentConditionCode())
                && Objects.equals(loadingVehicleNumber, act.getLoadingVehicleNumber())
                && Objects.equals(loadingVehicleType, act.getLoadingVehicleType())
                && Objects.equals(loadingActNumber, act.getLoadingActNumber())
                && Objects.equals(loadingAmount, act.getLoadingAmount())
                && Objects.equals(loadingAmountTotal, act.getLoadingAmountTotal())
                && Objects.equals(loadingActDate, act.getLoadingActDate())
                && Objects.equals(loadingShipmentConditionCode, act.getLoadingShipmentConditionCode())
                && Objects.equals(loadingActNumberData, act.getLoadingActNumberData())
                && Objects.equals(lossesExist, act.getLossesExist())
                && Objects.equals(loadingInstruction, act.getLoadingInstruction())
                && Objects.equals(loadingInstructionDate, act.getLoadingInstructionDate())
                && Objects.equals(customsCargoDeclaration, act.getCustomsCargoDeclaration())
                && Objects.equals(inspectorReport, act.getInspectorReport())
                && Objects.equals(cargoManifestStampDate, act.getCargoManifestStampDate())
                && Objects.equals(loadingContainerNumber, act.getLoadingContainerNumber())
                && Objects.equals(departurePortCode, act.getDeparturePortCode())
                && Objects.equals(destinationPortCode, act.getDestinationPortCode())
                && Objects.equals(destinationPointKnote, act.getDestinationPointKnote())
                && Objects.equals(materialCode, act.getMaterialCode())
                && Objects.equals(resourceOwnerCode, act.getResourceOwnerCode())
                && Objects.equals(transportLeg, act.getTransportLeg())
                && Objects.equals(operation, act.getOperation())
                && Objects.equals(shipmentCode, act.getShipmentCode())
                && Objects.equals(routeTelegram, act.getRouteTelegram())
                && Objects.equals(transshipmentPointCode, act.getTransshipmentPointCode())
                && Objects.equals(uomCode, act.getUomCode())
                && Objects.equals(enabledFifo, act.getEnabledFifo());
    }
}
