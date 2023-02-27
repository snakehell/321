package com.icicall.lukoil.superproject.domain.main.contracts;

import java.util.List;
import java.util.Optional;

/**
 * Типы контрактов (Справочник ИСУ Лукойл).
 */
public enum ContractType {
    /**
     * Сбытовой контракт.
     */
    SD,

    /**
     * Закупочный, комиссионный (поступление на ком) контракт.
     */
    MM,

    /**
     * Сбытовой заказ.
     */
    SO;

    private static final List<ContractType> VALUES = List.of(values());

    public static Optional<ContractType> find(String code) {
        return VALUES.stream()
                .filter(v -> v.name().equalsIgnoreCase(code))
                .findAny();
    }
}
