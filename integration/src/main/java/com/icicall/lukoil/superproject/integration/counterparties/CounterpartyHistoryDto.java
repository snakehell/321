package com.icicall.lukoil.superproject.integration.counterparties;

import lombok.Value;
import lombok.experimental.FieldNameConstants;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Историческая запись (справочник КССС "Контрагенты").
 */
@Value
@FieldNameConstants
public class CounterpartyHistoryDto {

    /**
     * Дата окончания действия исторической записи.
     */
    @NotNull(message = "Дата окончания действия исторической записи не указана")
    LocalDate endDate;

    /**
     * Дата начала действия исторической записи.
     */
    @NotNull(message = "Дата начала действия исторической записи не указана")
    LocalDate startDate;

    /**
     * Наименование.
     */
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
     * ИНН.
     */
    String inn;

    /**
     * ОКПО.
     */
    String okpo;

    /**
     * Юридический адрес.
     */
    String fullAddress;

    /**
     * Почтовый адрес.
     */
    String postAddress;

    /**
     * Cтрана контрагента.
     */
    String countryCode;
}
