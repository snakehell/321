package com.icicall.lukoil.superproject.integration.supplydirections;

import lombok.Value;

import javax.validation.constraints.NotBlank;

/**
 * Справочник КССС "Направления поставок".
 */
@Value
public class SupplyDirectionDto {

    /**
     * Код КССС.
     */
    @NotBlank(message = "Код КССС направления поставок не указан")
    String code;

    /**
     * Наименование.
     */
    @NotBlank(message = "Наименование направления поставок не указано")
    String name;

    /**
     * Наименование (англ).
     */
    String englishName;

    /**
     * Признак активности.
     */
    Boolean active;
}
