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
public class TariffCatalogItemDto extends AbstractUploadDocumentContentDto {
    /**
     * Идентификатор тарифного участка.
     * Поле TARIFFID.
     */
    @TemplateField(Fields.tariffId)
    String tariffId;

    /**
     * Начало действия тарифа.
     * Поле BEGDATE.
     */
    @TemplateField(value = Fields.startDate, type = FieldType.LOCAL_DATE)
    String startDate;

    /**
     * Наименование тарифного участка.
     * Поле TARIFFNAME.
     */
    @TemplateField(Fields.tariffName)
    String tariffName;

    /**
     * Цена.
     * Поле TARIFFVAL.
     */
    @TemplateField(Fields.tariffValue)
    String tariffValue;

    /**
     * Код типа тарифа.
     * Поле TARIFFCODE.
     */
    @TemplateField(Fields.typeCode)
    String typeCode;

    /**
     * Идентификатор исполнителя на участке магистрального нефтепровода.
     * Поле AOMNID.
     */
    @TemplateField(Fields.serviceProviderId)
    String serviceProviderId;

    /**
     * Название исполнителя на участке магистрального нефтепровода.
     * Поле AOMNNAME.
     */
    @TemplateField(Fields.serviceProvider)
    String serviceProvider;

    /**
     * Единица измерения.
     * Поле TARUNITCOD.
     */
    @TemplateField(Fields.unitCode)
    String unitCode;

    /**
     * Код валют.
     * Поле CURRENCYID.
     */
    @TemplateField(Fields.currencyId)
    String currencyId;

    /**
     * Валюта.
     * Поле CURRENCY.
     */
    @TemplateField(Fields.currency)
    String currency;

    /**
     * Корректировка.
     * Поле ISCHANGE.
     */
    @TemplateField(Fields.changeSign)
    String changeSign;

    /**
     * Доп.секция для наименования тарифного участка.
     * Поле TARIFFNAM2.
     */
    @TemplateField(Fields.comment)
    String comment;
}
