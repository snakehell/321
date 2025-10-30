package com.icicall.lukoil.superproject.integration.shipments;

import lombok.Data;

import java.time.LocalDate;

/**
 * Дата транспортных событий (СУПер).
 */
@Data
public class TransportEventDateDto {

    /**
     * Тип транспорта (способ транспортировки в кодировке КССС).
     */
    String transportType;

    /**
     * Номер документа отгрузки.
     */
    String actNumber;

    /**
     * Дата документа отгрузки.
     */
    LocalDate actDate;

    /**
     * Номер/наименование транспортного средства.
     */
    String vehicleNumber;

    /**
     * ID названия танкера в ИСУ СУПер.
     */
    String vehicleNameId;

    /**
     * ID первичной отгрузки, присвоенный в СУПер.
     */
    String initialShipmentId;

    /**
     * Внешний идентификатор отгрузки из ИСУ Поставки.
     */
    String msId;

    /**
     * Идентификатор позиции ТС в S4.
     */
    String code;

    /**
     * Идентификатор позиции квитанции в S4.
     */
    String ticketCode;

    /**
     * ID акта отгрузки с пункта перевалки.
     */
    String actId;

    /**
     * Дата прибытия в пункт назначения.
     */
    LocalDate arrival;

    /**
     * Дата пересечения границы.
     */
    LocalDate borderCrossing;

    /**
     * Место назначения (транспортный узел в кодировке КССС).
     */
    String arrivalLocation;

    /**
     * Место пересечения границы (транспортный узел в кодировке КССС).
     */
    String borderCrossingLocation;

    /**
     * Дата окончания экспедирования.
     */
    LocalDate expDate;

    /**
     * Место окончания экспедирования (транспортный узел в кодировке КССС).
     */
    String expEndLocation;
}
