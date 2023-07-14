package com.icicall.lukoil.superproject.integration.salesplaces;

import lombok.Value;
import lombok.experimental.FieldNameConstants;

import javax.validation.constraints.NotBlank;

/**
 * Район сбыта (Справочник КССС "Районы сбыта").
 */
@Value
@FieldNameConstants
public class SalesPlaceDto {
    @NotBlank(message = "Код КССС района сбыта не указан")
    String code;
    @NotBlank(message = "Наименование района сбыта не указано")
    String name;
    String fullName;
    String englishName;
    String salesPlaceCode;
    String countryCode;
    Boolean active;
}
