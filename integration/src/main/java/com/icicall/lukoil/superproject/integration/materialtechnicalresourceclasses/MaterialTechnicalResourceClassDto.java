package com.icicall.lukoil.superproject.integration.materialtechnicalresourceclasses;

import lombok.Value;

import javax.validation.constraints.NotBlank;

/**
 * Справочник КССС "Классы продуктов и услуг".
 */
@Value
public class MaterialTechnicalResourceClassDto {

    /**
     * Код КССС.
     */
    @NotBlank(message = "Код КССС класса продукта не указан")
    String code;

    /**
     * Наименование.
     */
    @NotBlank(message = "Наименование класса продукта не указано")
    String name;

    /**
     * Уровень иерархии.
     */
    Integer level;

    /**
     * Код КССС родительского класса.
     */
    String parentCode;

    /**
     * Код SIP.
     */
    String sip;

    /**
     * Комментарий.
     */
    String comment;
}
