package com.icicall.lukoil.superproject.integration.counterparties;

import lombok.Value;

import javax.validation.constraints.NotBlank;

/**
 * Справочник КССС "Контрагенты".
 */
@Value
public class CounterpartyDto {

    /**
     * Код КССС.
     */
    @NotBlank(message = "Код КССС контрагента не указан")
    String code;

    /**
     * Наименование.
     */
    @NotBlank(message = "Наименование контрагента не указано")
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
     * Юридический адрес.
     */
    String address;

    /**
     * Почтовый адрес.
     */
    String postAddress;

    /**
     * Телефон.
     */
    String phone;

    /**
     * ОКПО.
     */
    String okpo;

    /**
     * ИНН.
     */
    String inn;

    /**
     * ЖД код (Код МПС клиента).
     */
    String railwayCode;

    /**
     * Признак активности.
     */
    Boolean active;
}
