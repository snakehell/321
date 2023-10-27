package com.icicall.lukoil.superproject.domain.main.uploads.filescontent.tn;

import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.UploadDocumentContent;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * Платежи по сервисным участкам, плановая тарифная выручка.
 * Содержит стоимость поставки и тариф по каждой транспортной услуге для каждого исполнителя (ОАО МН) на маршруте.
 */
@Entity
@Table(name = "tn_service_payments")
@DiscriminatorValue(TnServicePayment.TYPE)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@ToString
public class TnServicePayment extends UploadDocumentContent {

    static final String TYPE = "TN_SERVICE_PAYMENTS";
    /**
     * ID заказа.
     * Поле ORDERID.
     */
    @Column(name = "orderid")
    String orderId;

    /**
     * Период исполнения.
     * Поле DATEPER.
     */
    @Column(name = "dateper")
    String period;

    /**
     * ID маршрута.
     * Поле SUPPLYID.
     */
    @Column(name = "supplyid")
    String routeId;

    /**
     * ID исполнителя.
     * Поле AOMNID.
     */
    @Column(name = "aomnid")
    String serviceProviderId;

    /**
     * Порядковый номер исполнителя.
     * Поле AOMNORD.
     */
    @Column(name = "aomnord")
    String serviceProviderOrderNumber;

    /**
     * Порядковый номер транспортной услуги.
     * Поле SERVORD.
     */
    @Column(name = "servord")
    String serviceOrderNumber;

    /**
     * ID транспортной услуги.
     * Поле SERVID.
     */
    @Column(name = "servid")
    String serviceId;

    /**
     * ID финансовой услуги.
     * Поле FSERVID.
     */
    @Column(name = "fservid")
    String financialServiceId;

    /**
     * Финальная услуга.
     * Поле FINNAME.
     */
    @Column(name = "finname")
    String financialService;

    /**
     * Принято, тыс.т..
     * Поле INPUT.
     */
    @Column(name = "input")
    String input;

    /**
     * Сдано, тыс.т..
     * Поле OUTPUT.
     */
    @Column(name = "output")
    String output;

    /**
     * Платеж по финансовой услуге, единицы в валюте TARCUR.
     * Поле TARIFSUM.
     */
    @Column(name = "tariffsum")
    String paymentSum;

    /**
     * Из них налог.
     * Поле TAXSUM.
     */
    @Column(name = "taxsum")
    String tax;

    /**
     * Платеж + налог.
     * Поле WHOLESUM.
     */
    @Column(name = "wholesum")
    String totalSum;

    /**
     * Значение тарифа (единиц валюты ТARCUR за TARUNIТCOD) .
     * Поле TARIFFRATE.
     */
    @Column(name = "tariffrate")
    String tariffRate;

    /**
     * Код ISO валюты.
     * Поле TARCUR.
     */
    @Column(name = "tarcur")
    String tariffCurrency;

    /**
     * Налог (проценты).
     * Поле TAXSERV.
     */
    @Column(name = "taxserv")
    String taxRate;

    /**
     * Код единицы тарификации (доп. Таблица).
     * Поле TARUNITCOD.
     */
    @Column(name = "tarunitcod")
    String unitCode;

    /**
     * Длина транспортной услуги.
     * Поле SERVLEN.
     */
    @Column(name = "servlen")
    String serviceLength;

    /**
     * Начисление от приема.
     * Поле CALCHEAD.
     */
    @Column(name = "calchead")
    String calcHead;

    /**
     * Дата начала действия тарифа.
     * Поле BEGINDATE.
     */
    @Column(name = "begindate")
    String startDate;

    /**
     * ID типа документа.
     * Поле TYPEDOCID.
     */
    @Column(name = "typedocid")
    String documentTypeId;

    /**
     * Номер задания на платеж.
     * Поле ZPPAYNUM.
     */
    @Column(name = "zppaynum")
    String paymentAssignmentNumber;

    /**
     * Порядковый номер ЗП.
     * Поле ZPORDNUM.
     */
    @Column(name = "zpordnum")
    String paymentAssignmentOrderNumber;
}
