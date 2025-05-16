package com.icicall.lukoil.superproject.integration.customcargodeclarations;

import com.icicall.lukoil.superproject.integration.common.Identifiable;
import lombok.Value;
import lombok.experimental.FieldNameConstants;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Справочник ИСУ Лукойл «Таможенные декларации».
 */
@Value
@FieldNameConstants
public class CustomCargoDeclarationDto implements Identifiable {
    /**
     * Идентификатор системы-получателя.
     */
    @NotBlank(message = "Идентификатор системы-получателя не указан")
    String systemReceiver;

    /**
     * Идентификатор системы-отправителя.
     */
    @NotBlank(message = "Идентификатор системы-отправителя не указан")
    String systemSender;

    /**
     * GUID сообщения.
     */
    @NotBlank(message = "GUID сообщения не указан")
    String messageGuid;

    /**
     * Метка времени отправки сообщения.
     */
    @NotNull(message = "Метка времени отправки сообщения не указана")
    Instant messageTimestamp;

    /**
     * Номер таможенной декларации.
     */
    @NotBlank(message = "Номер таможенной декларации не указан")
    String customCargoDeclarationId;

    /**
     * Номер контракта.
     */
    @NotBlank(message = "Номер контракта не указан")
    String contractNumber;

    /**
     * Регистрационный номер контракта.
     */
    @NotBlank(message = "Регистрационный номер контракта не указан")
    String contractRegNumber;

    /**
     * Код страны/Регион назначения.
     */
    @NotBlank(message = "Код страны/Регион назначения не указан")
    String countryCode;

    /**
     * Получатель.
     */
    @NotBlank(message = "Получатель не указан")
    String recipient;

    /**
     * Заказчик.
     */
    @NotBlank(message = "Заказчик не указан")
    String customer;

    /**
     * Инкотермс, часть 1 (справочник КССС «Условия поставок»).
     */
    @NotBlank(message = "Инкотермс часть 1 не указана")
    String inco;

    /**
     * Инкотермс, часть 2 (справочник КССС «Направления поставок»).
     */
    String inco2;

    /**
     * Инкотермс, часть 2 Текст.
     */
    String inco2Text;

    /**
     * Внешний номер декларации.
     */
    @NotBlank(message = "Внешний номер декларации не указан")
    String externalCustomCargoDeclarationNumber;

    /**
     * Тип таможенной декларации.
     */
    @NotBlank(message = "Тип таможенной декларации не указан")
    String type;

    /**
     * Производитель.
     */
    @NotBlank(message = "Производитель не указан")
    String producer;

    /**
     * Дата рег. ГТД.
     */
    @NotNull(message = "Дата рег. ГТД не указана")
    LocalDate registrationDate;

    /**
     * Номер комиссионного контракта.
     */
    String commissionContractNumber;

    /**
     * Массив позиций таможенных деклараций.
     */
    @Valid
    List<CustomCargoDeclarationPositionDto> positions;

    @Override
    public String getId() {
        return getCustomCargoDeclarationId();
    }
}
