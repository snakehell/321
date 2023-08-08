package com.icicall.lukoil.superproject.integration.customcargodeclarations;

import lombok.Value;
import lombok.experimental.FieldNameConstants;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Позиция таможенной декларации.
 */
@Value
@FieldNameConstants
public class CustomCargoDeclarationPositionDto {
    /**
     * Номер позиции таможенной декларации.
     */
    @NotNull(message = "Номер позиции таможенной декларации не указан")
    Integer customCargoDeclarationPosition;

    /**
     * Количество.
     */
    @NotNull(message = "Количество не указано")
    BigDecimal quantity;

    /**
     * Единица измерения.
     */
    @NotBlank(message = "Единица измерения не указана")
    String uomCode;

    /**
     * Статистический номер товара (ТНВЭД).
     */
    @NotBlank(message = "ТНВЭД не указан")
    String statisticalItemNumber;

    /**
     * Описание.
     */
    @NotBlank(message = "Описание не указано")
    String description;

    /**
     * Вес брутто.
     */
    @NotNull(message = "Вес брутто не указан")
    BigDecimal grossWeight;

    /**
     * Вес нетто.
     */
    @NotNull(message = "Вес нетто не указан")
    BigDecimal netWeight;

    /**
     * Ссылка на ПВД.
     */
    String temporaryCustomDeclaration;
}
