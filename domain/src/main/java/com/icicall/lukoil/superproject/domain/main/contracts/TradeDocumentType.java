package com.icicall.lukoil.superproject.domain.main.contracts;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Виды торговых документов (Справочник ИСУ Лукойл)..
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Getter
public enum TradeDocumentType {
    /**
     * ZCOM О:КТ ДогКомис(ком-р).
     */
    COMMISSION_AGENT(List.of(ContractType.MM), "ZCOM"),

    /**
     * ZPGD О:КТ Товары.
     */
    PRODUCTS(List.of(ContractType.MM), "ZPGD"),

    /**
     * ZRAW О:КТ Сырье.
     */
    RAW_MATERIALS(List.of(ContractType.MM), "ZRAW"),

    /**
     * ZSRV О:КТ Услуги (MM), ОиН:КТ Услуги (SD).
     */
    SERVICES(List.of(ContractType.MM, ContractType.SD), "ZSRV"),

    /**
     * ZDSC О:КТ Поставки.
     */
    SHIPMENT(List.of(ContractType.SD), "ZDSC"),

    /**
     * ZZAG О:ЗК Поставки.
     */
    SHIPMENT_SO(List.of(ContractType.SO), "ZZAG"),

    /**
     * ZCSO О:ЗК КомиссПоставки.
     */
    COMMISSION_SO(List.of(ContractType.SO), "ZCSO");

    private static final List<TradeDocumentType> VALUES = List.of(values());

    Collection<ContractType> contractTypes;
    String code;

    public static Optional<TradeDocumentType> find(String code) {
        return VALUES.stream()
                .filter(v -> v.getCode().equalsIgnoreCase(code))
                .findAny();
    }
}
