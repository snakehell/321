package com.icicall.lukoil.superproject.integration.contracts;

import com.icicall.lukoil.superproject.integration.common.Identifiable;
import lombok.Value;
import lombok.experimental.FieldNameConstants;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Справочник ИСУ Лукойл «Контракты».
 */
@Value
@FieldNameConstants
public class ContractDto implements Identifiable {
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
     * Торговый документ.
     */
    @NotBlank(message = "Номер торгового документа не указан")
    String contractNumber;

    /**
     * Тип контракта.
     */
    @NotBlank(message = "Тип контракта не указан")
    String contractType;

    /**
     * Дата создания записи.
     */
    @NotNull(message = "Дата создания записи не указан")
    LocalDate creationDate;

    /**
     * Имя исполнителя, создавшего объект.
     */
    @NotBlank(message = "Имя исполнителя не указано")
    String userName;

    /**
     * Вид торгового документа.
     */
    @NotBlank(message = "Вид торгового документа не указан")
    String documentType;

    /**
     * Дата начала действия.
     */
    LocalDate startDate;

    /**
     * Дата окончания действия.
     */
    LocalDate endDate;

    /**
     * Сбытовая организация.
     */
    String salesOrganization;

    /**
     * Канал сбыта.
     */
    String distributionChannel;

    /**
     * Сектор.
     */
    String division;

    /**
     * Контрагент.
     */
    @NotBlank(message = "Код контрагента не указан")
    String customer;

    /**
     * Реестровый номер договора.
     */
    @NotBlank(message = "Реестровый номер договора не указан")
    String regNumber;

    /**
     * Полный номер договора.
     */
    @NotBlank(message = "Полный номер договора не указан")
    String fullNumber;

    /**
     * Номер доп соглашения.
     */
    String additionalAgrNumber;

    /**
     * Тип таблицы пересчета в баррели (Группа клиентов 4).
     */
    String quantityConversionTable;

    /**
     * Полный номер вышестоящего договора.
     */
    String parentContractNumber;

    /**
     * Массив сортов нефти.
     */
    @Valid
    List<ContractOilTypeItemDto> oilTypesItems = new ArrayList<>();

    /**
     * Массив позиций договоров.
     */
    @Valid
    List<ContractPositionDto> positions = new ArrayList<>();

    @Override
    public String getId() {
        return contractNumber;
    }
}
