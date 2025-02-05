package com.icicall.lukoil.superproject.integration.subsoiltracts;

import lombok.Value;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Участок недропользования (Справочник КССС "Участки фонда недр").
 */
@Value
public class SubsoilTractDto {
    /**
     * Код КССС участка фонда недр или объекта водопользования.
     */
    @NotNull(message = "Код КССС участка не указан")
    Integer code;

    /**
     * Полное наименование участка фонда недр или объекта водопользования.
     */
    @NotBlank(message = "Полное наименование участка не указано")
    String name;

    /**
     * Полное наименование участка фонда недр по гос. документам.
     */
    @NotBlank(message = "Полное наименование участка по гос. документам не указано")
    String fullDocName;

    /**
     * Начало работы лицензионного участка.
     */
    LocalDate startDate;

    /**
     * Окончание работы лицензионного участка.
     */
    LocalDate endDate;

    /**
     * Описание участка фонда недр.
     */
    String remark;

    /**
     * Сокращенное наименование участка.
     */
    @NotBlank(message = "Сокращенное наименование участка не указано")
    String shortName;

    /**
     * Запись блокирована.
     */
    boolean blocked;
}
