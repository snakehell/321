package com.icicall.lukoil.superproject.common.uploads.filescontent.tn;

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
 * Платежи по сервисным участкам, плановая тарифная выручка.
 * Содержит стоимость поставки и тариф по каждой транспортной услуге для каждого исполнителя (ОАО МН) на маршруте.
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldNameConstants
public class ServicePaymentDto implements UploadDocumentContentDto {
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
     * ID заказа.
     * Поле ORDERID.
     */
    @TemplateField(Fields.orderId)
    String orderId;

    /**
     * Период исполнения.
     * Поле DATEPER.
     */
    @TemplateField(value = Fields.period, type = FieldType.LOCAL_DATE)
    String period;

    /**
     * ID маршрута.
     * Поле SUPPLYID.
     */
    @TemplateField(Fields.routeId)
    String routeId;

    /**
     * ID исполнителя.
     * Поле AOMNID.
     */
    @TemplateField(Fields.serviceProviderId)
    String serviceProviderId;

    /**
     * Порядковый номер исполнителя.
     * Поле AOMNORD.
     */
    @TemplateField(Fields.serviceProviderOrderNumber)
    String serviceProviderOrderNumber;

    /**
     * Порядковый номер транспортной услуги.
     * Поле SERVORD.
     */
    @TemplateField(Fields.serviceOrderNumber)
    String serviceOrderNumber;

    /**
     * ID транспортной услуги.
     * Поле SERVID.
     */
    @TemplateField(Fields.serviceId)
    String serviceId;

    /**
     * ID финансовой услуги.
     * Поле FSERVID.
     */
    @TemplateField(Fields.financialServiceId)
    String financialServiceId;

    /**
     * Финальная услуга.
     * Поле FINNAME.
     */
    @TemplateField(Fields.financialService)
    String financialService;

    /**
     * Принято, тыс.т..
     * Поле INPUT.
     */
    @TemplateField(Fields.input)
    String input;

    /**
     * Сдано, тыс.т..
     * Поле OUTPUT.
     */
    @TemplateField(Fields.output)
    String output;

    /**
     * Платеж по финансовой услуге, единицы в валюте TARCUR.
     * Поле TARIFSUM.
     */
    @TemplateField(Fields.paymentSum)
    String paymentSum;

    /**
     * Из них налог.
     * Поле TAXSUM.
     */
    @TemplateField(Fields.tax)
    String tax;

    /**
     * Платеж + налог.
     * Поле WHOLESUM.
     */
    @TemplateField(Fields.totalSum)
    String totalSum;

    /**
     * Значение тарифа (единиц валюты ТARCUR за TARUNIТCOD) .
     * Поле TARIFFRATE.
     */
    @TemplateField(Fields.tariffRate)
    String tariffRate;

    /**
     * Код ISO валюты.
     * Поле TARCUR.
     */
    @TemplateField(Fields.tariffCurrency)
    String tariffCurrency;

    /**
     * Налог (проценты).
     * Поле TAXSERV.
     */
    @TemplateField(Fields.taxRate)
    String taxRate;

    /**
     * Код единицы тарификации (доп. Таблица).
     * Поле TARUNITCOD.
     */
    @TemplateField(Fields.unitCode)
    String unitCode;

    /**
     * Длина транспортной услуги.
     * Поле SERVLEN.
     */
    @TemplateField(Fields.serviceLength)
    String serviceLength;

    /**
     * Начисление от приема.
     * Поле CALCHEAD.
     */
    @TemplateField(Fields.calcHead)
    String calcHead;

    /**
     * Дата начала действия тарифа.
     * Поле BEGINDATE.
     */
    @TemplateField(value = Fields.startDate, type = FieldType.LOCAL_DATE)
    String startDate;

    /**
     * ID типа документа.
     * Поле TYPEDOCID.
     */
    @TemplateField(value = Fields.documentTypeId)
    String documentTypeId;

    /**
     * Номер задания на платеж.
     * Поле ZPPAYNUM.
     */
    @TemplateField(value = Fields.paymentAssignmentNumber)
    String paymentAssignmentNumber;

    /**
     * Порядковый номер ЗП.
     * Поле ZPORDNUM.
     */
    @TemplateField(value = Fields.paymentAssignmentOrderNumber)
    String paymentAssignmentOrderNumber;
}
