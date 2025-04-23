package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

/**
 * Строка excel отчета из РМ "Танкерные номинации".
 */
@Value
@Builder
public class TankerloadPrintedForm {

    /**
     * ID.
     */
    UUID tankerloadId;

    /**
     * Тип груза.
     */
    CargoType cargoType;

    /**
     * Статус номинации - Удалена/Не удалена.
     */
    boolean deleted;

    /**
     * Статус танкера - Ожидает погрузки/Погружен.
     */
    LoadingStatus loadingStatus;

    /**
     * Порт.
     */
    String departurePointName;

    /**
     * Позиция (очередность погрузки).
     */
    String loadingOrderPosition;

    /**
     * Причал.
     */
    String berth;

    /**
     * Дата погрузки, с.
     */
    Date shippingDateSince;

    /**
     * Дата погрузки, по.
     */
    Date shippingDateTill;

    /**
     * Дата фактической погрузки.
     */
    Date actualLoadingDate;

    /**
     * Название танкера.
     */
    String tankerName;

    /**
     * Флаг танкера.
     */
    String tankerFlag;

    /**
     * Масса брутто к отгрузке, т.
     */
    BigDecimal plannedGrossVolume;

    /**
     * Масса нетто к отгрузке, т.
     */
    BigDecimal plannedNetVolume;

    /**
     * Масса брутто факт, т.
     */
    BigDecimal shippedGrossVolume;

    /**
     * Масса нетто факт, т.
     */
    BigDecimal shippedNetVolume;

    /**
     * Объем факт, баррель.
     */
    BigDecimal shippedBarrels;

    /**
     * Пункт разгрузки.
     */
    String unloadPoint;

    /**
     * Покупатели.
     */
    String loadingInstructionCustomerNames;

    /**
     * Погрузочные инструкции.
     */
    String loadingInstructionDocumentNumbers;

    /**
     * Груз.
     */
    String cargo;

    /**
     * Связанные ПП (Номера ПП, Номер МП (если заполнен, то указан в скобках)).
     */
    String linkedPlanBatches;

    /**
     * Связанные ПД (Номера и даты связанных документов, перечисление уникальных актов).
     */
    String linkedTransshipmentActs;

    /**
     * Наименование инспектора.
     */
    String surveyorName;

    /**
     * Дата чартера.
     */
    String charterPartyDates;

    /**
     * Контракт.
     */
    String contracts;
}
