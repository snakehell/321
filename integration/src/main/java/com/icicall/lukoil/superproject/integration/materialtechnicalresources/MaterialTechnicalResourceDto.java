package com.icicall.lukoil.superproject.integration.materialtechnicalresources;

import lombok.Value;

import javax.validation.constraints.NotBlank;

/**
 * Справочник КССС "ТМЦ и услуги".
 */
@Value
public class MaterialTechnicalResourceDto {

    /**
     * Код КССС.
     */
    @NotBlank(message = "Код КССС продукта не указан")
    String code;

    /**
     * Наименование.
     */
    @NotBlank(message = "Наименование продукта не указано")
    String name;

    /**
     * Полное наименование.
     */
    String fullName;

    /**
     * Наименование (англ).
     */
    String englishName;

    /**
     * Код КССС родительского класса (справочник КССС "Классы продуктов и услуг").
     */
    String materialClassCode;

    /**
     * Наименование нормативного документа (ГОСТ...).
     */
    String document;

    /**
     * Признак активности.
     */
    Boolean active;
}
