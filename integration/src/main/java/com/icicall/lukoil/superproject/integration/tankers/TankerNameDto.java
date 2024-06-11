package com.icicall.lukoil.superproject.integration.tankers;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Название танкера (СУПер).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TankerNameDto {
    /**
     * ID названия танкера в ИСУ СУПер.
     */
    String id;

    /**
     * Название судна.
     */
    String nameRu;

    /**
     * Название судна на английском языке.
     */
    String nameEn;

    /**
     * Дата начала действия названия.
     */
    LocalDate sinceDate;

    /**
     * Дата окончания действия названия.
     */
    LocalDate tillDate;
}

