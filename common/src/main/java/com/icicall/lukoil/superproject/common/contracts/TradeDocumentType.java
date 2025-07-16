package com.icicall.lukoil.superproject.common.contracts;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.List;

/**
 * Виды торговых документов (Справочник ИСУ Лукойл).
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Getter
public enum TradeDocumentType {
    /**
     * ZCOM О:КТ ДогКомис(ком-р).
     */
    COMMISSION_AGENT(List.of(ContractType.MM)),

    /**
     * ZPGD О:КТ Товары.
     */
    PRODUCTS(List.of(ContractType.MM)),

    /**
     * ZRAW О:КТ Сырье.
     */
    RAW_MATERIALS(List.of(ContractType.MM)),

    /**
     * ZSRV О:КТ Услуги (MM), ОиН:КТ Услуги (SD).
     */
    SERVICES(List.of(ContractType.MM, ContractType.SD)),

    /**
     * ZDSC О:КТ Поставки.
     */
    SHIPMENT(List.of(ContractType.SD)),

    /**
     * ZZAG О:ЗК Поставки.
     */
    SHIPMENT_SO(List.of(ContractType.SO)),

    /**
     * ZCSO О:ЗК КомиссПоставки.
     */
    COMMISSION_SO(List.of(ContractType.SO));

    Collection<ContractType> contractTypes;
}
