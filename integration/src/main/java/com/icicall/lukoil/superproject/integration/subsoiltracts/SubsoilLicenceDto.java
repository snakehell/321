package com.icicall.lukoil.superproject.integration.subsoiltracts;

import lombok.Value;
import lombok.experimental.FieldNameConstants;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Данные по лицензии.
 */
@Value
@FieldNameConstants
public class SubsoilLicenceDto {
    /**
     * Идентификатор лицензии (код лицензии в ИС «Недропользование 2»).
     */
    @NotNull(message = "Код лицензии в ИС «Недропользование 2» не указан")
    Integer externalId;

    /**
     * Код НСИ лицензии.
     */
    @NotNull(message = "Код НСИ лицензии не указан")
    Integer licenceCode;

    /**
     * Код КССС общества-недропользователя из справочника «Контрагенты».
     */
    String rightholderCode;

    /**
     * Код КССС общества-недропользователя из справочника «Особые группы компаний, юридических и физических лиц».
     */
    Integer historicalRightholderCode;

    /**
     * Номер лицензии.
     */
    @NotNull(message = "Номер лицензии не указан")
    Integer licenceNumber;

    /**
     * Серия лицензии.
     */
    @NotBlank(message = "Серия лицензии не указана")
    String licenceSeries;

    /**
     * Код НСИ вида лицензии из справочника «Виды лицензий».
     */
    @NotBlank(message = "Код НСИ вида лицензии не указан")
    String licenceTypeCode;

    /**
     * Название участка по лицензии.
     */
    @NotBlank(message = "Название участка по лицензии не указано")
    String tractLicenceName;

    /**
     * Дата начала по лицензионному соглашению.
     */
    @NotNull(message = "Дата начала по лицензионному соглашению не указана")
    LocalDate startDate;

    /**
     * Дата окончания по лицензионному соглашению.
     */
    @NotNull(message = "Дата окончания по лицензионному соглашению не указана")
    LocalDate endDate;

    /**
     * Дата окончания с учетом дополнений.
     */
    @NotNull(message = "Дата окончания с учетом дополнений не указана")
    LocalDate additionEndDate;

    /**
     * Код НСИ статуса из справочника «Статусы активности лицензий».
     */
    @NotBlank(message = "Код НСИ статуса не указан")
    String licenceStatusCode;
}
