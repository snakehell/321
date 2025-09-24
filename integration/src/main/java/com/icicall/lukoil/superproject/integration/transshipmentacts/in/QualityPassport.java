package com.icicall.lukoil.superproject.integration.transshipmentacts.in;

import lombok.Value;
import lombok.experimental.FieldNameConstants;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Данные паспорта качества.
 */
@Value
@FieldNameConstants
public class QualityPassport {
    /**
     * Номер паспорта качества.
     */
    @NotBlank(message = "Номер паспорта качества не указан")
    String qualityPassportNumber;

    /**
     * Дата паспорта качества.
     */
    @NotNull(message = "Дата паспорта качества не указана")
    LocalDate qualityPassportDate;
}
