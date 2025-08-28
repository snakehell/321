package com.icicall.lukoil.superproject.integration.counterparties;

import com.icicall.lukoil.superproject.integration.utils.BlockedValidationGroup;
import lombok.Value;
import lombok.experimental.FieldNameConstants;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.groups.Default;
import java.util.ArrayList;
import java.util.List;

/**
 * Справочник КССС "Контрагенты".
 */
@Value
@FieldNameConstants
public class CounterpartyDto {

    /**
     * Код КССС.
     */
    @NotBlank(groups = {Default.class, BlockedValidationGroup.class}, message = "Код КССС контрагента не указан")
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

    /**
     * Cтрана контрагента.
     */
    String countryCode;

    /**
     * Список исторических записей контрагента.
     */
    @Valid
    List<CounterpartyHistoryDto> histories = new ArrayList<>();
}
