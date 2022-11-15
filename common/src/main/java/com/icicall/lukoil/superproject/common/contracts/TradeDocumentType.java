package com.icicall.lukoil.superproject.common.contracts;

/**
 * Виды торговых документов (Справочник ИСУ Лукойл)..
 */
public enum TradeDocumentType {
    /**
     * ZCOM О:КТ ДогКомис(ком-р).
     */
    COMMISSION_AGENT,

    /**
     * ZPGD О:КТ Товары.
     */
    PRODUCTS,

    /**
     * ZRAW О:КТ Сырье.
     */
    RAW_MATERIALS,

    /**
     * ZSRV О:КТ Услуги (MM), ОиН:КТ Услуги (SD).
     */
    SERVICES,

    /**
     * ZDSC О:КТ Поставки.
     */
    SHIPMENT,

    /**
     * ZCRO О:КТ ДогКомис(ком-т).
     */
    COMMITTEE,

    /**
     * ZFUT О:КТ Фьючерсный.
     */
    FUTURES,

    /**
     * ZCFC О:КТ КонПк(сторонн).
     */
    THIRD_PARTY_SHIPMENT,

    /**
     * ZDSC О:КТ ЦенДопСогл.
     */
    PRICE_ADD_AGREEMENT
}
