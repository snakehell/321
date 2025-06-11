package com.icicall.lukoil.superproject.common.web.cargomovement.printedform;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.SubsoilTractVolumeWithLicenceInfo;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadData;
import lombok.Builder;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.NonFinal;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Строка excel отчета из РМ "Движение грузов".
 */
@Value
@Builder
public class CargoMovementPrintedFormPosition {

    /**
     * Id.
     */
    UUID cargoMovementId;

    /**
     * Тип груза (enum).
     */
    CargoType cargoType;

    /**
     * Тип груза.
     */
    @NonFinal
    @Setter
    String cargoTypeRu;

    /**
     * Статус передачи в ИСУ ЛУКОЙЛ.
     */
    TransferStatus transferStatus;

    /**
     * Статус передачи в ИСУ ЛУКОЙЛ.
     */
    @NonFinal
    @Setter
    String transferStatusToLukoil;

    /**
     * Текст последнего ответа от ИСУ ЛУКОЙЛ.
     */
    String lastResponseMessageFromLukoil;

    /**
     * Статус.
     */
    String status;

    /**
     * Тип документа.
     */
    String documentType;

    /**
     * Номер документа.
     */
    String documentNumber;

    /**
     * Дата документа.
     */
    Date documentDate;

    /**
     * Дата прибытия.
     */
    Date arrivalDate;

    /**
     * Условие отгрузки.
     */
    String shipmentCondition;

    /**
     * Транспортное средство.
     */
    String vehicleNumber;

    /**
     * Название танкера.
     */
    String tankerName;

    /**
     * Данные танкерной номинации.
     */
    TankerloadData tankerloadData;

    /**
     * Номер ГТД.
     */
    String ccdNumber;

    /**
     * Пункт отгрузки.
     */
    String shipmentPointName;

    /**
     * Узел операции.
     */
    String operationPointName;

    /**
     * Пункт назначения.
     */
    String destinationPointName;

    /**
     * Продукт.
     */
    String productName;

    /**
     * Признак удаления позиции.
     */
    boolean deleted;

    /**
     * Номер документа предыдущего плеча.
     */
    String previousActNumber;

    /**
     * Дата документа предыдущего плеча.
     */
    Date previousActDate;

    /**
     * Транспортное средство предыдущего плеча.
     */
    String previousActVehicleNumber;

    /**
     * Масса нетто, т.
     */
    BigDecimal netMassInTons;

    /**
     * Единица измерения.
     */
    String uomCode;

    /**
     * Система измерения.
     */
    @NonFinal
    @Setter
    String measurementSystem;

    /**
     * Масса брутто, т.
     */
    BigDecimal grossMassInTons;

    /**
     * Масса нетто ГОСТ, т.
     */
    BigDecimal netMassInTonsByGost;

    /**
     * Объем, баррели.
     */
    BigDecimal grossVolumeInBarrels;

    /**
     * Номер документа отгрузки.
     */
    String shipmentDocumentNumber;

    /**
     * Транспортное средство в отгрузке.
     */
    String vehicleOnShipment;

    /**
     * Дата отгрузки.
     */
    Date shipmentDate;

    /**
     * Номер плановой партии.
     */
    Integer planBatchNumber;

    /**
     * Дата плановой партии.
     */
    LocalDate planBatchDate;

    /**
     * Месяц поставки плановой партии.
     */
    @NonFinal
    @Setter
    String planBatchShippingPeriod;

    /**
     * Номер маршрутного поручения (МП).
     */
    String routeTelegramNumber;

    /**
     * Номер таблицы конвертации.
     */
    String conversionTableNumber;

    /**
     * Плотность нефти при 15 °C, г/куб. см.
     */
    BigDecimal oilDensityAt15Degrees;

    /**
     * Плотность нефти при 20 °C, г/куб. см.
     */
    BigDecimal oilDensityAt20Degrees;

    /**
     * Содержание воды (массовая доля), %.
     */
    BigDecimal waterMassPercentage;

    /**
     * Содержание механических примесей (массовая доля), %.
     */
    BigDecimal sedimentsMassPercentage;

    /**
     * Содержание серы (массовая доля), %.
     */
    BigDecimal sulfurSaltsMassPercentage;

    /**
     * Содержание хлорсод. солей (массовая доля), %.
     */
    BigDecimal chlorineSaltsMassPercentage;

    /**
     * Содержание хлорсод. солей (массовая концентрация), мг/дм³.
     */
    BigDecimal chlorineSaltsMassConcentration;

    /**
     * Контракт.
     */
    String salesContractNumber;

    /**
     * Договор.
     */
    String purchaseContractNumber;

    /**
     * Список с информацией о соответствующих лицензионных участках.
     */
    List<SubsoilTractVolumeWithLicenceInfo> subsoilTracts;

    /**
     * Дата (дата создания) маршрутного поручения (МП).
     */
    Date routeTelegramDate;
}
