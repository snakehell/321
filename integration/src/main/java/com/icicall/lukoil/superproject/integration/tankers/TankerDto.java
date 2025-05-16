package com.icicall.lukoil.superproject.integration.tankers;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Collection;

/**
 * Танкер (СУПер).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TankerDto {
    /**
     * Код транспортного средства.
     */
    String code;

    /**
     * Признак удаления.
     */
    Boolean deleted;

    /**
     * Идентификатор судна IMO.
     */
    String imo;

    /**
     * MMSI.
     */
    String mmsi;

    /**
     * Тип танкера.
     */
    String type;

    /**
     * Владелец судна.
     */
    String owner;

    /**
     * Длина.
     */
    BigDecimal length;

    /**
     * Ширина.
     */
    BigDecimal width;

    /**
     * Максимальный объем.
     */
    BigDecimal maxCapacity;

    /**
     * Максимальная осадка.
     */
    BigDecimal maxDraught;

    /**
     * Флаг.
     */
    String flag;

    /**
     * Список названий танкера.
     */
    Collection<TankerNameDto> tankerNames;
}
