package com.icicall.lukoil.superproject.integration.subsoiltracts;

import lombok.Value;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

/**
 * Данные по лицензионному участку.
 */
@Value
public class SubsoilTractDto {
    /**
     * Код НСИ лицензионного участка.
     */
    @NotNull(message = "Код НСИ лицензионного участка не указан")
    Integer tractCode;

    /**
     * Название участка.
     */
    @NotBlank(message = "Название участка не указано")
    String tractName;

    /**
     * Данные по лицензии у лицензионного участка.
     */
    @Valid
    List<SubsoilLicenceDto> licences = new ArrayList<>();
}
