package com.icicall.lukoil.superproject.integration.subsoillicences;

import lombok.Value;
import lombok.experimental.FieldNameConstants;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Лицензии (Справочник КССС "Лицензии").
 */
@Value
@FieldNameConstants
public class SubsoilLicenceDto {
    /**
     * Код КССС лицензии.
     */
    @NotNull(message = "Код КССС лицензии не указан")
    Integer code;

    /**
     * Отображаемое наименование.
     */
    @NotBlank(message = "Наименование лицензии не указано")
    String name;

    /**
     * Компания, получившая лицензию.
     */
    @NotBlank(message = "Компания, получившая лицензию, не указана")
    String companyCode;

    /**
     * Статус лицензии.
     */
    @NotBlank(message = "Статус лицензии не указан")
    String statusCode;

    /**
     * Тип лицензии.
     */
    @NotBlank(message = "Тип лицензии не указан")
    String typeCode;

    /**
     * Дата заключения лицензионного договора.
     */
    @NotNull(message = "Дата заключения лицензионного договора не указана")
    LocalDate date;

    /**
     * Дата вступления в действие лицензионного договора.
     */
    @NotNull(message = "Дата вступления в действие лицензионного договора не указана")
    LocalDate startDate;

    /**
     * Дата завершения лицензионного договора.
     */
    @NotNull(message = "Дата завершения лицензионного договора не указана")
    LocalDate endDate;

    /**
     * Описание лицензии.
     */
    String remark;

    /**
     * Код участка недропользования.
     */
    @NotNull(message = "Лицензионный участок не указан")
    Integer tractCode;

    /**
     * Индекс серии лицензии.
     */
    @NotBlank(message = "Индекс серии лицензии не указан")
    String series;

    /**
     * Номер лицензии.
     */
    @NotBlank(message = "Номер лицензии не указан")
    String number;

    /**
     * Вид лицензии.
     */
    @NotBlank(message = "Вид лицензии не указан")
    String type;

    /**
     * Запись блокирована.
     */
    boolean blocked;

    /**
     * Дата завершения лицензионного договора согласно бланку лицензии.
     */
    LocalDate blankEndDate;
}
