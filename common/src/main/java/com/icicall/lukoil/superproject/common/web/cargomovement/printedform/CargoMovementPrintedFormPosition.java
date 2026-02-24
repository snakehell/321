package com.icicall.lukoil.superproject.common.web.cargomovement.printedform;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.ChildDocumentDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.MassComparisonStatus;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.SalesMarket;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDataDto;
import com.icicall.lukoil.superproject.common.web.planbatches.SubsoilTractVolumeWithLicenceInfo;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadData;
import com.icicall.lukoil.superproject.common.web.utils.NameHolder;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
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
     * Id документа.
     */
    UUID cargoMovementId;

    /**
     * Id позиции.
     */
    UUID positionId;

    /**
     * Тип груза.
     */
    CargoType cargoType;

    /**
     * Статус передачи в ИСУ ЛУКОЙЛ.
     */
    TransferStatus transferStatus;

    /**
     * Статус передачи доп.  док-тов в ИСУ ЛУКОЙЛ.
     */
    TransferStatus additionalDocumentsTransferStatus;

    /**
     * Статус передачи трансп. событий.
     */
    TransferStatus transportEventDatesStatus;

    /**
     * Статус прогрузки.
     */
    MassComparisonStatus massComparisonStatus;

    /**
     * Текст последнего ответа от ИСУ ЛУКОЙЛ.
     */
    String lastResponseMessageFromLukoil;

    /**
     * Статус.
     */
    ApprovalStatus status;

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
     * Дата поставки.
     */
    Date deliveryDate;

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
     * Пункты отгрузки.
     */
    List<RouteNodeDto> shipmentPoints;

    /**
     * Узел операции.
     */
    NameHolder operationPoint;

    /**
     * Пункт назначения.
     */
    NameHolder destinationPoint;

    /**
     * Продукт.
     */
    NameHolder product;

    /**
     * Признак удаления позиции.
     */
    boolean deleted;

    /**
     * Статус подтверждения.
     */
    boolean confirmed;

    /**
     * Индикатор переадресации.
     */
    boolean routeChangeIndicator;

    /**
     * Основной.
     */
    boolean primaryPosition;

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
     * Перечисление Номер плановой партии (Месяц поставки плановой партии) в порядке возрастания номера ПП.
     */
    List<DocumentInfo> planBatches;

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
     * Сбытовой заказ.
     */
    String salesOrder;

    /**
     * Список с информацией о соответствующих лицензионных участках.
     */
    List<SubsoilTractVolumeWithLicenceInfo> subsoilTracts;

    /**
     * Дата (дата создания) маршрутного поручения (МП).
     */
    Date routeTelegramDate;

    /**
     * Перечисление Номер МП от Дата МП в порядке возрастания номера связанной ПП.
     */
    List<DocumentInfo> routeTelegrams;

    /**
     * Производители.
     */
    List<CounterpartyDto> producers;

    /**
     * Покупатели.
     */
    List<CounterpartyDto> buyers;

    /**
     * Поле отображает остаток для приема на узле <br/>
     * Расчет по формуле: Масса, т - сумма Масс позиций следующего плеча.
     */
    BigDecimal remains;

    /**
     * Поле отображает отклонение при сливе для отгрузки с НПЗ и отгрузки с узла. <br/>
     * Расчет по формуле: Масса, т - сумма Масс позиций следующего плеча. <br/>
     * Значение заполняется только в случае, если у документа существует хотя бы один не удалённый дочерний документ.
     */
    BigDecimal drainDeviation;

    /**
     * Поле отображает процент отклонения при сливе для отгрузки с НПЗ и отгрузки с узла. <br/>
     * Расчет по формуле: 100% * (Отклонение при сливе / Масса нетто документа)
     */
    BigDecimal drainDeviationPercent;

    /**
     * Поле отображает отклонение от предыдущего плеча. <br/>
     * Заполняется в режиме отчета "Прием на узле".
     */
    BigDecimal previousShoulderDeviation;

    /**
     * Дочерние документы.
     */
    @Builder.Default
    List<ChildDocumentDto> childDocuments = new ArrayList<>();

    /**
     * Пункт прибытия.
     */
    NameHolder arrivalPoint;

    /**
     * Дата пересечения границы РФ.
     */
    Date borderCrossingDate;

    /**
     * Пункт пересечения границы РФ.
     */
    NameHolder borderCrossingPoint;

    /**
     * Пункт окончания экспедирования.
     */
    NameHolder forwardingTerminationPoint;

    /**
     * Дата окончания экспедирования.
     */
    Date forwardingTerminationDate;

    /**
     * Внешний код.
     */
    String code;

    /**
     * Система-отправитель.
     */
    String systemSender;

    /**
     * Код квитанции ИСУ ЛУКОЙЛ.
     */
    String ticketCode;

    /**
     * Рынок.
     */
    SalesMarket salesMarket;

    /**
     * Разнарядка на отгрузку.
     */
    String shipmentOrder;

    /**
     * Заявка на отгрузку.
     */
    String shipmentRequest;

    /**
     * Номер позиции.
     */
    String shipmentOrderPosition;

    /**
     * Код позиции заявки на отгрузку.
     */
    String shipmentRequestPosition;

    /**
     * Дата отгрузки.
     */
    Date shippingDate;

    /**
     * Масса чистая, т.
     */
    BigDecimal netWeight;

    /**
     * Количество, шт.
     */
    BigDecimal quantity;

    /**
     * Грузополучатель.
     */
    NameHolder consignee;

    /**
     * Грузоотправитель.
     */
    NameHolder shipper;

    /**
     * Экспедитор.
     */
    NameHolder forwarder;

    /**
     * Владелец ресурса.
     */
    NameHolder resourceOwner;

    /**
     * Плательщик.
     */
    NameHolder payer;

    /**
     * Паспорт качества.
     */
    String certificateOfQuality;

    /**
     * Номер разнарядки (месячной).
     */
    String orderNumberLukoil;

    /**
     * Код позиции разнарядки (месячной).
     */
    String orderPositionLukoil;

    /**
     * Станция перехода границы.
     */
    NameHolder borderCrossingStation;

    /**
     * Код категории движения средств.
     */
    String moveCategory;

    /**
     * Поручения на погрузку.
     */
    List<DocumentInfo> loadingOrdersInfo;

    /**
     * Дата штампа CM.
     */
    String stampDatesInfo;

    /**
     * Позиция номинации.
     */
    String nominationPositionsInfo;

    /**
     * Номер контейнера.
     */
    String containerNumber;

    /**
     * Сорт нефти.
     */
    NameHolder oilType;

    /**
     * Район сбыта.
     */
    NameHolder salesPlace;

    /**
     * Данные излишка.
     */
    InventoryPositionDataDto surplus;

    @SuppressWarnings("unused")
    public boolean isOilProduct() {
        return cargoType == CargoType.OIL_PRODUCT;
    }
}
