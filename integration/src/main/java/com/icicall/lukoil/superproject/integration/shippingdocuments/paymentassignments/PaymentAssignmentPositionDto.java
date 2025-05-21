package com.icicall.lukoil.superproject.integration.shippingdocuments.paymentassignments;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Collection;

/**
 * Позиции заданий на платеж (СУПер).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentAssignmentPositionDto {
    /**
     * Уникальный идентификатор позиции документа.
     */
    String id;

    /**
     * Уникальный идентификатор позиции документа.
     */
    String parentPositionId;

    /**
     * Номер позиции задания на платёж.
     */
    String documentPostfix;

    /**
     * Код кредитора (участок) (код контрагента справочника КССС «Контрагенты»).
     */
    String serviceProviderCode;

    /**
     * Порядковый номер транспортной услуги контрагента.
     */
    String serviceSerialNumber;

    /**
     * Код услуги (код продукта справочника КССС «Продукты»).
     */
    String serviceCode;

    /**
     * Код единицы измерения массы (код единицы измерения справочника КССС «Единицы измерения»).
     */
    String uomCode;

    /**
     * Код валюты (код валюты справочника КССС «Валюты»).
     */
    String currencyCode;

    /**
     * Приём на УМН.
     */
    BigDecimal quantityIn;

    /**
     * Сдача на УМН.
     */
    BigDecimal quantityOut;

    /**
     * Тариф на тонну/км для УМН.
     */
    BigDecimal tariff;

    /**
     * Сумма по тарифу для УМН (без НДС).
     */
    BigDecimal paymentSum;

    /**
     * Сумма НДС для УМН.
     */
    BigDecimal vat;

    /**
     * Ставка НДС (%).
     */
    Integer vatRate;

    /**
     * Код платежа Транснефти.
     */
    String paymentCode;

    /**
     * Расчётный счёт.
     */
    String bankAccount;

    /**
     * Корреспондентский счёт.
     */
    String correspondentAccount;

    /**
     * Банковский идентификационный код (БИК).
     */
    String bic;

    /**
     * Признак удаления.
     * Передача в WS S4HANA:
     * true - удалено
     * пусто - не удалено
     */
    Boolean deleted;

    /**
     * Тарифные участки.
     */
    Collection<TariffSectionDto> tariffSections;
}
