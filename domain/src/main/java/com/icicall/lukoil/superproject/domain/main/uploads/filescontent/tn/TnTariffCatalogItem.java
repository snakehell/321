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
 * Полный перечень всех участков маршрута с тарифами транспортировки нефти.
 */
@Entity
@Table(name = "tn_tariff_catalog_items")
@DiscriminatorValue(TnTariffCatalogItem.TYPE)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@ToString
public class TnTariffCatalogItem extends UploadDocumentContent {

    static final String TYPE = "TN_TARIFF_CATALOG";

    /**
     * Идентификатор типа тарифа.
     * Поле TARIFFID.
     */
    @Column(name = "TARIFFID")
    String tariffId;

    /**
     * Начало действия тарифа.
     * Поле BEGDATE.
     */
    @Column(name = "BEGDATE")
    String startDate;

    /**
     * Название тарифа.
     * Поле TARIFFNAME.
     */
    @Column(name = "TARIFFNAME")
    String tariffName;

    /**
     * Номер договора.
     * Поле TARIFFVAL.
     */
    @Column(name = "TARIFFVAL")
    String tariffValue;

    /**
     * Код типа тарифа.
     * Поле TARIFFCODE.
     */
    @Column(name = "TARIFFCODE")
    String typeCode;

    /**
     * Идентификатор магистрального нефтепровода.
     * Поле AOMNID.
     */
    @Column(name = "AOMNID")
    String serviceProviderId;

    /**
     * Название МН.
     * Поле AOMNNAME.
     */
    @Column(name = "AOMNNAME")
    String serviceProvider;

    /**
     * Единица измерения.
     * Поле TARUNITCOD.
     */
    @Column(name = "TARUNITCOD")
    String unitCode;

    /**
     * Код валют.
     * Поле CURRENCYID.
     */
    @Column(name = "CURRENCYID")
    String currencyId;

    /**
     * Валюта.
     * Поле CURRENCY.
     */
    @Column(name = "CURRENCY")
    String currency;

    /**
     * Корректировка.
     * Поле ISCHANGE.
     */
    @Column(name = "ISCHANGE")
    String changeSign;

    /**
     * Комментарий.
     * Поле TARIFFNAM2.
     */
    @Column(name = "TARIFFNAM2")
    String comment;
}
