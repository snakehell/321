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
 * Заказ на транспорт.
 * Содержит стоимость поставки и тариф по каждой транспортной услуге для каждого исполнителя (ОАО МН) на маршруте.
 */
@Entity
@Table(name = "tn_orders")
@DiscriminatorValue(TnOrder.TYPE)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@ToString
public class TnOrder extends UploadDocumentContent {

    static final String TYPE = "TN_ORDERS";
    /**
     * ID заказа.
     * Поле ORDERID.
     */
    @Column(name = "ORDERID")
    String orderId;

    /**
     * Номер заказа.
     * Поле ORDERNUM.
     */
    @Column(name = "ORDERNUM")
    String orderNumber;

    /**
     * Номер ЗП.
     * Поле PAYORDER.
     */
    @Column(name = "PAYORDER")
    String paymentAssignmentNumber;

    /**
     * Номер договора.
     * Поле CONTRNO.
     */
    @Column(name = "CONTRNO")
    String contractNumber;

    /**
     * Дата заказа.
     * Поле DATEORDER.
     */
    @Column(name = "DATEORDER")
    String orderDate;

    /**
     * Период транспортировки.
     * Поле DATEPERIOD.
     */
    @Column(name = "DATEPERIOD")
    String transportationPeriod;

    /**
     * Номер МП.
     * Поле NUMMP.
     */
    @Column(name = "NUMMP")
    String routeTelegramNumber;

    /**
     * Дата создания МП.
     * Поле CREATEMP.
     */
    @Column(name = "CREATEMP")
    String routeTelegramCreationDate;

    /**
     * Идентификатор статуса.
     * Поле STATUSID.
     */
    @Column(name = "STATUSID")
    String statusId;

    /**
     * Название статуса.
     * Поле STATUS.
     */
    @Column(name = "STATUS")
    String status;

    /**
     * Объем заказа.
     * Поле VOIL.
     */
    @Column(name = "VOIL")
    String volume;

    /**
     * Расчет с головы/с конца.
     * Поле CALCHEAD.
     */
    @Column(name = "CALCHEAD")
    String calcHead;

    /**
     * ID грузоотправителя.
     * Поле GROID.
     */
    @Column(name = "GROID")
    String consignorId;

    /**
     * Грузоотправитель.
     * Поле GRONAME.
     */
    @Column(name = "GRONAME")
    String consignor;

    /**
     * Идентификатор производителя.
     * Поле PRZID.
     */
    @Column(name = "PRZID")
    String producerId;

    /**
     * Название производителя.
     * Поле PRZNAME.
     */
    @Column(name = "PRZNAME")
    String producer;

    /**
     * Идентификатор второго производителя.
     * Поле SECRZID.
     */
    @Column(name = "SECRZID")
    String secondProducerId;

    /**
     * Второй производитель.
     * Поле SECPRZNAME.
     */
    @Column(name = "SECPRZNAME")
    String secondProducer;

    /**
     * ID грузополучателя.
     * Поле GRPID.
     */
    @Column(name = "GRPID")
    String consigneeId;

    /**
     * Грузополучатель.
     * Поле GRPNAME.
     */
    @Column(name = "GRPNAME")
    String consignee;

    /**
     * ID первого владельца.
     * Поле VLDID.
     */
    @Column(name = "VLDID")
    String firstOwnerId;

    /**
     * Первый владелец.
     * Поле VLDNAME.
     */
    @Column(name = "VLDNAME")
    String firstOwner;

    /**
     * ID пункта назначения.
     * Поле THEENDID.
     */
    @Column(name = "THEENDID")
    String destinationPointId;

    /**
     * Пункт назначения.
     * Поле THEENDNAME.
     */
    @Column(name = "THEENDNAME")
    String destinationPoint;

    /**
     * ID экспортера.
     * Поле EXPORTERID.
     */
    @Column(name = "EXPORTERID")
    String exporterId;

    /**
     * Экспортер.
     * Поле EXPORTNAME.
     */
    @Column(name = "EXPORTNAME")
    String exporter;

    /**
     * Лицензия.
     * Поле LICENCE.
     */
    @Column(name = "LICENCE")
    String licence;

    /**
     * Декларация.
     * Поле DECLARE.
     */
    @Column(name = "DECLARATION")
    String declaration;

    /**
     * ID страны.
     * Поле COUNTRYID.
     */
    @Column(name = "COUNTRYID")
    String countryId;

    /**
     * Страна.
     * Поле COUNTRY.
     */
    @Column(name = "COUNTRY")
    String country;

    /**
     * ID плательщика.
     * Поле PAYERID.
     */
    @Column(name = "PAYERID")
    String payerId;

    /**
     * Плательщик.
     * Поле PAYERNAME.
     */
    @Column(name = "PAYERNAME")
    String payer;

    /**
     * ID типа оплаты.
     * Поле PAYCONDID.
     */
    @Column(name = "PAYCONDID")
    String paymentConditionId;

    /**
     * Тип оплаты.
     * Поле PAYCOND.
     */
    @Column(name = "PAYCOND")
    String paymentCondition;

    /**
     * Плановая дата платежа.
     * Поле PLANPAYDAT.
     */
    @Column(name = "PLANPAYDAT")
    String paymentPlanDate;

    /**
     * ID категории поставки.
     * Поле SUPPLYCATI.
     */
    @Column(name = "SUPPLYCATI")
    String supplyCategoryId;

    /**
     * Категория поставки.
     * Поле SUPPLYCAT.
     */
    @Column(name = "SUPPLYCAT")
    String supplyCategory;

    /**
     * ID типа поставки.
     * Поле SUPPTYPEID.
     */
    @Column(name = "SUPPTYPEID")
    String supplyTypeId;

    /**
     * Тип поставки.
     * Поле SUPPTYPE.
     */
    @Column(name = "SUPPTYPE")
    String supplyType;

    /**
     * ID специального условия поставки.
     * Поле SPECCONDID.
     */
    @Column(name = "SPECCONDID")
    String specialSupplyConditionId;

    /**
     * Специальное условие поставки.
     * Поле SPECCOND.
     */
    @Column(name = "SPECCOND")
    String specialSupplyCondition;

    /**
     * ID дополнительного условия поставки.
     * Поле DOPCONDID.
     */
    @Column(name = "DOPCONDID")
    String additionalSupplyConditionId;

    /**
     * Дополнительное условие поставки.
     * Поле DOPCOND.
     */
    @Column(name = "DOPCOND")
    String additionalSupplyCondition;

    /**
     * ID маршрута.
     * Поле SUPPLYID.
     */
    @Column(name = "SUPPLYID")
    String routeId;

    /**
     * Маршрут.
     * Поле SUPPLYNAME.
     */
    @Column(name = "SUPPLYNAME")
    String route;

    /**
     * ID последнего владельца.
     * Поле LASTVLID.
     */
    @Column(name = "LASTVLID")
    String lastOwnerId;

    /**
     * Последний владелец.
     * Поле LASTVLNAME.
     */
    @Column(name = "LASTVLNAME")
    String lastOwner;

    /**
     * ID ПСП приема.
     * Поле BEGID.
     */
    @Column(name = "BEGID")
    String acceptancePointId;

    /**
     * ПСП приема.
     * Поле BEGNAME.
     */
    @Column(name = "BEGNAME")
    String acceptancePoint;

    /**
     * ID продукта.
     * Поле CARGOID.
     */
    @Column(name = "CARGOID")
    String materialId;

    /**
     * Продукт.
     * Поле CARGONAME.
     */
    @Column(name = "CARGONAME")
    String material;
}
