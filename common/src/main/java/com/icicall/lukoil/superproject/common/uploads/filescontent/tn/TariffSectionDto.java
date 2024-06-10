package com.icicall.lukoil.superproject.common.uploads.filescontent.tn;

import com.icicall.lukoil.superproject.common.uploads.FieldType;
import com.icicall.lukoil.superproject.common.uploads.TemplateField;
import com.icicall.lukoil.superproject.common.uploads.filescontent.AbstractUploadDocumentContentDto;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import lombok.experimental.FieldNameConstants;

/**
 * Заказ на транспорт.
 * Содержит стоимость поставки и тариф по каждой транспортной услуге для каждого исполнителя (ОАО МН) на маршруте.
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@FieldNameConstants
public class TariffSectionDto extends AbstractUploadDocumentContentDto {
    /**
     * ID маршрута.
     * Поле SUPPLYID.
     */
    @TemplateField(Fields.routeId)
    String routeId;

    /**
     * Маршрут.
     * Поле SUPPLYNAME.
     */
    @TemplateField(Fields.route)
    String route;

    /**
     * ID исполнителя.
     * Поле AOMNID.
     */
    @TemplateField(Fields.serviceProviderId)
    String serviceProviderId;

    /**
     * Исполнитель.
     * Поле AOMNNAME.
     */
    @TemplateField(Fields.serviceProvider)
    String serviceProvider;

    /**
     * Номер участка в маршруте.
     * Поле TARIFNUM.
     */
    @TemplateField(Fields.tariffSectionOrderNumber)
    String tariffSectionOrderNumber;

    /**
     * ID тарифного участка.
     * Поле TARIFSECID.
     */
    @TemplateField(Fields.tariffSectionId)
    String tariffSectionId;

    /**
     * Тарифный участок.
     * Поле SECNAME.
     */
    @TemplateField(Fields.tariffSectionName)
    String tariffSectionName;

    /**
     * ID вида транспортной услуги.
     * Поле SERVICEID.
     */
    @TemplateField(Fields.serviceId)
    String serviceId;

    /**
     * Транспортная услуга.
     * Поле SERVNAME.
     */
    @TemplateField(Fields.serviceName)
    String serviceName;

    /**
     * Длина тарифного участка.
     * Поле SECLEN.
     */
    @TemplateField(Fields.tariffSectionLength)
    String tariffSectionLength;

    /**
     * Норма потерь тарифного участка.
     * Поле SECLOST.
     */
    @TemplateField(Fields.tariffSectionLossRate)
    String tariffSectionLossRate;

    /**
     * Дата действия параметров участка.
     * Поле BEGDATE.
     */
    @TemplateField(value = Fields.startDate, type = FieldType.LOCAL_DATE)
    String startDate;
}
