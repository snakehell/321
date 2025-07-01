package com.icicall.lukoil.superproject.integration.arrivalinfo;

import lombok.Value;
import lombok.experimental.FieldNameConstants;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Данные по прибытию и окончанию экспедирования.
 */
@Value
@FieldNameConstants
public class ArrivalInfoDto {
    /**
     * Дата накладной.
     */
    @NotNull(message = "Дата накладной не указана")
    LocalDate waybillDate;

    /**
     * Номер накладной.
     */
    @NotBlank(message = "Номер накладной не указан")
    String waybillNumber;

    /**
     * Номер транспортного средства.
     */
    @NotBlank(message = "Номер транспортного средства не указан")
    String vehicleNumber;

    /**
     * Дата прибытия.
     */
    LocalDate borderCrossingDate;

    /**
     * Пункт прибытия.
     */
    String borderCrossingLocationCode;

    /**
     * Пункт окончания экспедирования.
     */
    @NotBlank(message = "Пункт окончания экспедирования не указан")
    String arrivalLocationCode;

    /**
     * Дата окончания экспедирования.
     */
    @NotNull(message = "Дата окончания экспедирования не указана")
    LocalDate arrivalDate;
}

