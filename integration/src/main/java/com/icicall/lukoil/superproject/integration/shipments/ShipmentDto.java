package com.icicall.lukoil.superproject.integration.shipments;

import com.icicall.lukoil.superproject.integration.enums.Action;
import lombok.Value;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Отгрузки нефтепродуктов НПЗ или продукции НХЗ.
 */
@Value
public class ShipmentDto {

    /**
     * Идентификатор позиции в ИСУ Переработка.
     */
    @NotBlank(message = "Идентификатор позиции не указан")
    String code;

    /**
     * Рынок сбыта.
     */
    String salesMarket;

    /**
     * Номер задания на отгрузку в ИСУ Переработка.
     */
    @NotBlank(message = "Номер задания на отгрузку не указан")
    String orderNumber;

    /**
     * Номер заявки на отгрузки.
     */
    String transportationOrder;

    /**
     * Код строки заявки на отгрузку в ИСУ Поставки.
     */
    String transportationOrderPosition;

    @NotNull(message = "Действие не указано")
    Action action;

    /**
     * Код строки разнарядки.
     */
    @NotBlank(message = "Код строки разнарядки не указан")
    String orderCode;

    /**
     * Дата отгрузки.
     */
    LocalDate date;

    /**
     * Номер ГТД (Customs Cargo Declaration).
     */
    String ccd;

    /**
     * Код материал (Справочник КССС "ТМЦ и услуги").
     */
    @NotBlank(message = "Код материала не указан")
    String productCode;

    /**
     * Вес, тонн.
     */
    BigDecimal weight;

    /**
     * Вес чистый (без примесей), тонн.
     */
    BigDecimal netWeight;

    /**
     * Единицы измерения весовых полей.
     */
    String weightUom;

    /**
     * Единица измерения чистого веса netWeight (сконвертированная).
     */
    String netWeightUomCode;

    /**
     * При отгрузке фасованной продукции количество в штуках.
     */
    BigDecimal quantity;

    /**
     * Номер накладной.
     */
    String waybillNumber;

    /**
     * Номер транспортного средства.
     */
    String vehicleNumber;

    /**
     * Категория движения ТМЦ.
     */
    String flowCategory;

    /**
     * Код вида отгрузки.
     */
    String shipmentConditionTypeCode;

    /**
     * Код станции отправления, КССС.
     */
    String departureStationCode;

    /**
     * Код станции назначения, КССС.
     */
    String destinationStationCode;

    /**
     * Код завода, КССС.
     */
    @NotNull(message = "Код завода не указан")
    String refineryCode;

    /**
     * Код грузоотправителя, КССС.
     */
    String shipperCode;

    /**
     * Код получателя, КССС.
     */
    String consigneeCode;

    /**
     * Код экспедитора, КССС.
     */
    String forwarderCode;

    /**
     * Код владельца ресурса, КССС.
     */
    String ownerCode;

    /**
     * Статус поставки.
     */
    boolean confirmed;

    /**
     * Код плательщика, КССС.
     */
    String payerCode;

    /**
     * Паспорт качества.
     */
    String certificateOfQuality;

    /**
     * Код позиции квитанции в ИСУ Поставки.
     */
    String ticketCode;

    /**
     * Номер маршрутного поручения в ИСУ Поставки.
     */
    String routeTelegramNumber;

    /**
     * Номер разнарядки ИСУ ЛУКОЙЛ.
     */
    String orderNumberLukoil;

    /**
     * Код строки разнарядки (месячной) ИСУ ЛУКОЙЛ / ИСУ ЛЛК.
     */
    String orderPositionLukoil;

    /**
     * Код станции пограничного перехода, КССС.
     */
    String borderCrossingStationCode;

    /**
     * Дата отгрузки.
     */
    LocalDate shipmentDate;

    /**
     * Идентификатор системы-отправителя.
     */
    String systemSender;

    /**
     * Номер контракта между Заказчиком и грузополучателем.
     */
    String contractNumber;
}
