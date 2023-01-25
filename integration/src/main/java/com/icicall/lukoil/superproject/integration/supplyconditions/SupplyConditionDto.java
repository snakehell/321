package com.icicall.lukoil.superproject.integration.supplyconditions;

import lombok.Value;

import javax.validation.constraints.NotBlank;

/**
 * Справочник КССС "Условия поставок".
 */
@Value
public class SupplyConditionDto {

    /**
     * Код КССС.
     */
    @NotBlank(message = "Код КССС условия поставки не указан")
    String code;

    /**
     * Наименование.
     */
    @NotBlank(message = "Наименование условия поставки не указано")
    String name;

    /**
     * Описание.
     */
    String description;

    /**
     * Признак активности.
     */
    Boolean active;
}
