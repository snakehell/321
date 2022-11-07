package com.icicall.lukoil.superproject.integration.contracts;

import lombok.Value;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * Позиция контракта (Справочник ИСУ Лукойл «Контракты»).
 */
@Value
public class ContractPositionDto {

    /**
     * Торговый документ.
     */
    @NotBlank(message = "Торговый документ не указан")
    String contractNumber;

    /**
     * Позиция торгового документа.
     */
    @NotNull(message = "Позиция торгового документа не указана")
    Integer contractPosition;

    /**
     * Код продукта справочника КССС «Продукты» (Продукт).
     */
    @NotBlank(message = "Номер материала не указан")
    String materialCode;

    /**
     * Договорное количество в ПЕ.
     */
    @NotBlank(message = "Договорное количество не указано")
    String quantity;

    /**
     * Продажная ЕИ.
     */
    @NotBlank(message = "Продажная ЕИ не указана")
    String uom;

    /**
     * Инкотермс, часть 1.
     */
    String inco;

    /**
     * Инкотермс, часть 2.
     */
    String inco2;

    /**
     * Признак удаления (X - удалено, пусто - не удалено).
     */
    String deleted;
}
