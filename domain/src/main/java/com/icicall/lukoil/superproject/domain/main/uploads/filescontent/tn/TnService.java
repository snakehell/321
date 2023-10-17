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
 * Раскладка по сервисным участкам, плановый объем.
 * Содержит описание маршрута поставки с перечнем исполнителей (ОАО МН) на маршруте, плановыми объемами транспортировки
 * по каждому исполнителю в разрезе транспортных услуг.
 */
@Entity
@Table(name = "tn_services")
@DiscriminatorValue(TnService.TYPE)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@ToString
public class TnService extends UploadDocumentContent {

    static final String TYPE = "TN_SERVICE";

    /**
     * ID заказа.
     * Поле ORDERID.
     */
    @Column(name = "ORDERID")
    String orderId;

    /**
     * Период транспортировки.
     * Поле DATEPER.
     */
    @Column(name = "DATEPER")
    String period;

    /**
     * ID исполнителя на маршруте.
     * Поле AOMNID.
     */
    @Column(name = "AOMNID")
    String serviceProviderId;

    /**
     * Исполнитель на маршруте.
     * Поле AOMNNAME.
     */
    @Column(name = "AOMNNAME")
    String serviceProvider;

    /**
     * Номер исполнителя на маршруте.
     * Поле AOMNORD.
     */
    @Column(name = "AOMNORD")
    String serviceProviderOrderNumber;

    /**
     * Номер услуги.
     * Поле SERVORD.
     */
    @Column(name = "SERVORD")
    String serviceOrderNumber;

    /**
     * ID транспортной услуги.
     * Поле SERVTYPEID.
     */
    @Column(name = "SERVTYPEID")
    String serviceTypeId;

    /**
     * Транспортная услуга.
     * Поле SERVTYPE.
     */
    @Column(name = "SERVTYPE")
    String serviceType;

    /**
     * Объем на приеме.
     * Поле INPUT.
     */
    @Column(name = "INPUT")
    String input;

    /**
     * Объем на сдаче.
     * Поле OUTPUT.
     */
    @Column(name = "OUTPUT")
    String output;

    /**
     * Потери на транспортной услуге.
     * Поле LOST.
     */
    @Column(name = "LOST")
    String serviceLoss;

    /**
     * Норма потерь на транспортной услуге.
     * Поле LOSTNORM.
     */
    @Column(name = "LOSTNORM")
    String serviceLossRate;
}
