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
 * Тарифные участки маршрута.
 * Содержит описание тарифных участков маршрута.
 */
@Entity
@Table(name = "tn_tariff_sections")
@DiscriminatorValue(TnTariffSection.TYPE)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@ToString
public class TnTariffSection extends UploadDocumentContent {

    static final String TYPE = "TN_TARIFF_SECTIONS";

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
     * ID исполнителя.
     * Поле AOMNID.
     */
    @Column(name = "AOMNID")
    String serviceProviderId;

    /**
     * Исполнитель.
     * Поле AOMNNAME.
     */
    @Column(name = "AOMNNAME")
    String serviceProvider;

    /**
     * Номер участка в маршруте.
     * Поле TARIFNUM.
     */
    @Column(name = "TARIFNUM")
    String tariffSectionOrderNumber;

    /**
     * ID тарифного участка.
     * Поле TARIFSECID.
     */
    @Column(name = "TARIFSECID")
    String tariffSectionId;

    /**
     * Тарифный участок.
     * Поле SECNAME.
     */
    @Column(name = "SECNAME")
    String tariffSectionName;

    /**
     * ID вида транспортной услуги.
     * Поле SERVICEID.
     */
    @Column(name = "SERVICEID")
    String serviceId;

    /**
     * Транспортная услуга.
     * Поле SERVNAME.
     */
    @Column(name = "SERVNAME")
    String serviceName;

    /**
     * Длина тарифного участка.
     * Поле SECLEN.
     */
    @Column(name = "SECLEN")
    String tariffSectionLength;

    /**
     * Норма потерь тарифного участка.
     * Поле SECLOST.
     */
    @Column(name = "SECLOST")
    String tariffSectionLossRate;

    /**
     * Дата действия параметров участка.
     * Поле BEGDATE.
     */
    @Column(name = "BEGDATE")
    String startDate;
}
