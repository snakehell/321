package com.icicall.lukoil.superproject.integration.contracts;

import lombok.ToString;
import lombok.Value;
import lombok.experimental.FieldNameConstants;

import javax.validation.constraints.NotBlank;

/**
 * Данные инкотермс для позиции контракта (Справочник ИСУ Лукойл «Контракты»).
 */
@Value
@FieldNameConstants
@ToString(onlyExplicitlyIncluded = true)
public class IncotermsItemDto {
    /**
     * Инкотермс, версия (год ввода).
     */
    @ToString.Include
    String version;

    /**
     * Инкотермс, часть 1.
     */
    @NotBlank(message = "Условие поставки (Инкотермс, часть 1) не указано")
    @ToString.Include
    String inco;

    /**
     * Инкотермс, часть 2.
     */
    @NotBlank(message = "Направление поставки (Инкотермс, часть 2) не указано")
    @ToString.Include
    String inco2;

    /**
     * Инкотермс, часть 3.
     */
    String inco3;
}
