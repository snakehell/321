package com.icicall.lukoil.superproject.integration.contracts;

import lombok.Value;
import lombok.experimental.FieldNameConstants;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

/**
 * Позиция контракта (Справочник ИСУ Лукойл «Контракты»).
 */
@Value
@FieldNameConstants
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
     * Признак удаления (X - удалено, пусто - не удалено).
     */
    String deleted;

    /**
     * Массив условий инкотермс.
     */
    @Valid
    List<IncotermsItemDto> incotermsItems = new ArrayList<>();
}
