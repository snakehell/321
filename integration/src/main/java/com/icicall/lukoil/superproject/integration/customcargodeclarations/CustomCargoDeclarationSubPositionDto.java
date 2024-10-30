package com.icicall.lukoil.superproject.integration.customcargodeclarations;

import lombok.Value;
import lombok.experimental.FieldNameConstants;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Подпозиция таможенной декларации.
 */
@Value
@FieldNameConstants
public class CustomCargoDeclarationSubPositionDto {
    /**
     * Уникальный идентификатор документа на стороне СУПер.
     */
    @NotBlank(message = "Уникальный идентификатор документа на стороне СУПер не указан")
    String actId;

    /**
     * Количество.
     */
    @NotNull(message = "Количество не указано")
    BigDecimal quantity;

    /**
     * Единица измерения (код единицы измерения справочника КССС «Единицы измерения»).
     */
    @NotBlank(message = "Единица измерения не указана")
    String uom;
}
