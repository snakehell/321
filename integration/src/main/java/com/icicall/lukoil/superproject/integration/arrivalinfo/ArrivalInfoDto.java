package com.icicall.lukoil.superproject.integration.arrivalinfo;

import lombok.Value;
import lombok.experimental.FieldNameConstants;
import org.springframework.util.StringUtils;

import javax.validation.constraints.AssertTrue;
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
    @NotNull(message = "Дата прибытия не указана")
    LocalDate arrivalDate;

    /**
     * Пункт прибытия.
     */
    @NotBlank(message = "Пункт прибытия не указан")
    String arrivalLocationCode;

    /**
     * Пункт окончания экспедирования.
     */
    String expLocationCode;

    /**
     * Дата окончания экспедирования.
     */
    LocalDate expDate;

    /**
     * Дата пересечения границы РФ.
     */
    LocalDate borderCrossingDate;

    /**
     * Место пересечения границы РФ.
     */
    String borderCrossingLocationCode;

    @AssertTrue(message = "Поле expLocationCode обязательно при заполненном поле expDate")
    @SuppressWarnings("unused")
    public boolean isExpDateValid() {
        return expDate == null || StringUtils.hasText(expLocationCode);
    }

    @AssertTrue(message = "Поле borderCrossingLocationCode обязательно при заполненном поле borderCrossingDate")
    @SuppressWarnings("unused")
    public boolean isBorderCrossingLocationCodeValid() {
        return borderCrossingDate == null || StringUtils.hasText(borderCrossingLocationCode);
    }
}
