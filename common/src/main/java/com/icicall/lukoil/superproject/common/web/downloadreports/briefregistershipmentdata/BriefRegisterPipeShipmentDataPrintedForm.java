package com.icicall.lukoil.superproject.common.web.downloadreports.briefregistershipmentdata;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Excel отчет из РМ "Краткий реестр данных по отгрузкам" (условие отгрузки: трубопровод).
 */
@Value
@Builder
public class BriefRegisterPipeShipmentDataPrintedForm {
    /**
     * Дата документа.
     */
    LocalDate shipmentDate;

    /**
     * Узел операции.
     */
    String routeNode;

    /**
     * Контрагент.
     */
    String counterparty;

    /**
     * Масса нетто, т.
     */
    BigDecimal volumeTon;

    /**
     * Масса брутто, т.
     */
    BigDecimal volumeTonGross;

    /**
     * Масса нетто ГОСТ, т.
     */
    BigDecimal volumeTonGost;

    /**
     * Объем, баррели.
     */
    BigDecimal volumeBarrels;

    /**
     * Плотность нефти при 20 °C.
     */
    BigDecimal density20;

    /**
     * Коэффициент перевода.
     */
    BigDecimal conversionCoefficient;

    /**
     * Сорт нефти.
     */
    String oilType;
}
