package com.icicall.lukoil.superproject.integration.contracts;

import lombok.ToString;
import lombok.Value;
import lombok.experimental.FieldNameConstants;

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
    String oilTypeCode;
}
