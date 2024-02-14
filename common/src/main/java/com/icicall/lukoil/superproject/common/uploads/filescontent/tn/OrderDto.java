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
 * Заказ на транспорт.
 * Содержит стоимость поставки и тариф по каждой транспортной услуге для каждого исполнителя (ОАО МН) на маршруте.
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldNameConstants
public class OrderDto implements UploadDocumentContentDto {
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
     * Номер заказа.
     * Поле ORDERNUM.
     */
    @TemplateField(Fields.orderNumber)
    String orderNumber;

    /**
     * Номер ЗП.
     * Поле PAYORDER.
     */
    @TemplateField(Fields.paymentAssignmentNumber)
    String paymentAssignmentNumber;

    /**
     * Номер договора.
     * Поле CONTRNO.
     */
    @TemplateField(Fields.contractNumber)
    String contractNumber;

    /**
     * Дата заказа.
     * Поле DATEORDER.
     */
    @TemplateField(value = Fields.orderDate, type = FieldType.LOCAL_DATE)
    String orderDate;

    /**
     * Период транспортировки.
     * Поле DATEPERIOD.
     */
    @TemplateField(value = Fields.transportationPeriod, type = FieldType.LOCAL_DATE)
    String transportationPeriod;

    /**
     * Номер МП.
     * Поле NUMMP.
     */
    @TemplateField(Fields.routeTelegramNumber)
    String routeTelegramNumber;

    /**
     * Дата создания МП.
     * Поле CREATEMP.
     */
    @TemplateField(value = Fields.routeTelegramCreationDate, type = FieldType.LOCAL_DATE)
    String routeTelegramCreationDate;

    /**
     * Идентификатор статуса.
     * Поле STATUSID.
     */
    @TemplateField(Fields.statusId)
    String statusId;

    /**
     * Название статуса.
     * Поле STATUS.
     */
    @TemplateField(Fields.status)
    String status;

    /**
     * Объем заказа.
     * Поле VOIL.
     */
    @TemplateField(Fields.volume)
    String volume;

    /**
     * Расчет с головы/с конца.
     * Поле CALCHEAD.
     */
    @TemplateField(Fields.calcHead)
    String calcHead;

    /**
     * ID грузоотправителя.
     * Поле GROID.
     */
    @TemplateField(Fields.consignorId)
    String consignorId;

    /**
     * Грузоотправитель.
     * Поле GRONAME.
     */
    @TemplateField(Fields.consignor)
    String consignor;

    /**
     * Идентификатор производителя.
     * Поле PRZID.
     */
    @TemplateField(Fields.producerId)
    String producerId;

    /**
     * Название производителя.
     * Поле PRZNAME.
     */
    @TemplateField(Fields.producer)
    String producer;

    /**
     * Идентификатор второго производителя.
     * Поле SECRZID.
     */
    @TemplateField(Fields.secondProducerId)
    String secondProducerId;

    /**
     * Второй производитель.
     * Поле SECPRZNAME.
     */
    @TemplateField(Fields.secondProducer)
    String secondProducer;

    /**
     * ID грузополучателя.
     * Поле GRPID.
     */
    @TemplateField(Fields.consigneeId)
    String consigneeId;

    /**
     * Грузополучатель.
     * Поле GRPNAME.
     */
    @TemplateField(Fields.consignee)
    String consignee;

    /**
     * ID первого владельца.
     * Поле VLDID.
     */
    @TemplateField(Fields.firstOwnerId)
    String firstOwnerId;

    /**
     * Первый владелец.
     * Поле VLDNAME.
     */
    @TemplateField(Fields.firstOwner)
    String firstOwner;

    /**
     * ID пункта назначения.
     * Поле THEENDID.
     */
    @TemplateField(Fields.destinationPointId)
    String destinationPointId;

    /**
     * Пункт назначения.
     * Поле THEENDNAME.
     */
    @TemplateField(Fields.destinationPoint)
    String destinationPoint;

    /**
     * ID экспортера.
     * Поле EXPORTERID.
     */
    @TemplateField(Fields.exporterId)
    String exporterId;

    /**
     * Экспортер.
     * Поле EXPORTNAME.
     */
    @TemplateField(Fields.exporter)
    String exporter;

    /**
     * Лицензия.
     * Поле LICENCE.
     */
    @TemplateField(Fields.licence)
    String licence;

    /**
     * Декларация.
     * Поле DECLARE.
     */
    @TemplateField(Fields.declaration)
    String declaration;

    /**
     * ID страны.
     * Поле COUNTRYID.
     */
    @TemplateField(Fields.countryId)
    String countryId;

    /**
     * Страна.
     * Поле COUNTRY.
     */
    @TemplateField(Fields.country)
    String country;

    /**
     * ID плательщика.
     * Поле PAYERID.
     */
    @TemplateField(Fields.payerId)
    String payerId;

    /**
     * Плательщик.
     * Поле PAYERNAME.
     */
    @TemplateField(Fields.payer)
    String payer;

    /**
     * ID типа оплаты.
     * Поле PAYCONDID.
     */
    @TemplateField(Fields.paymentConditionId)
    String paymentConditionId;

    /**
     * Тип оплаты.
     * Поле PAYCOND.
     */
    @TemplateField(Fields.paymentCondition)
    String paymentCondition;

    /**
     * Плановая дата платежа.
     * Поле PLANPAYDAT.
     */
    @TemplateField(value = Fields.paymentPlanDate, type = FieldType.LOCAL_DATE)
    String paymentPlanDate;

    /**
     * ID категории поставки.
     * Поле SUPPLYCATI.
     */
    @TemplateField(Fields.supplyCategoryId)
    String supplyCategoryId;

    /**
     * Категория поставки.
     * Поле SUPPLYCAT.
     */
    @TemplateField(Fields.supplyCategory)
    String supplyCategory;

    /**
     * ID типа поставки.
     * Поле SUPPTYPEID.
     */
    @TemplateField(Fields.supplyTypeId)
    String supplyTypeId;

    /**
     * Тип поставки.
     * Поле SUPPTYPE.
     */
    @TemplateField(Fields.supplyType)
    String supplyType;

    /**
     * ID специального условия поставки.
     * Поле SPECCONDID.
     */
    @TemplateField(Fields.specialSupplyConditionId)
    String specialSupplyConditionId;

    /**
     * Специальное условие поставки.
     * Поле SPECCOND.
     */
    @TemplateField(Fields.specialSupplyCondition)
    String specialSupplyCondition;

    /**
     * ID дополнительного условия поставки.
     * Поле DOPCONDID.
     */
    @TemplateField(Fields.additionalSupplyConditionId)
    String additionalSupplyConditionId;

    /**
     * Дополнительное условие поставки.
     * Поле DOPCOND.
     */
    @TemplateField(Fields.additionalSupplyCondition)
    String additionalSupplyCondition;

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
     * ID последнего владельца.
     * Поле LASTVLID.
     */
    @TemplateField(Fields.lastOwnerId)
    String lastOwnerId;

    /**
     * Последний владелец.
     * Поле LASTVLNAME.
     */
    @TemplateField(Fields.lastOwner)
    String lastOwner;

    /**
     * ID ПСП приема.
     * Поле BEGID.
     */
    @TemplateField(Fields.acceptancePointId)
    String acceptancePointId;

    /**
     * ПСП приема.
     * Поле BEGNAME.
     */
    @TemplateField(Fields.acceptancePoint)
    String acceptancePoint;

    /**
     * ID продукта.
     * Поле CARGOID.
     */
    @TemplateField(value = Fields.materialId)
    String materialId;

    /**
     * Продукт.
     * Поле CARGONAME.
     */
    @TemplateField(value = Fields.material)
    String material;
}
