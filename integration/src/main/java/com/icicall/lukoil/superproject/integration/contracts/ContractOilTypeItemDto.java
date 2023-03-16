package com.icicall.lukoil.superproject.integration.contracts;

import lombok.ToString;
import lombok.Value;
import lombok.experimental.FieldNameConstants;

import javax.validation.constraints.NotBlank;

/**
 * Сорт нефти в рамках контракта (Справочник КССС "Сорта нефти").
 */
@Value
@FieldNameConstants
@ToString
public class ContractOilTypeItemDto {

    /**
     * Сорт нефти.
     */
    @NotBlank(message = "Сорт нефти не указан")
    String oilType;
}
