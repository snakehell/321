package com.icicall.lukoil.superproject.integration.transshipmentacts.in.loadingacts;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.AcceptanceData;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.QualityIndicators;
import lombok.EqualsAndHashCode;
import lombok.Setter;
import lombok.ToString;
import lombok.Value;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.NonFinal;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Value
@FieldNameConstants
public class LoadingActDto {
    /**
     * Идентификатор расходной накладной из ИСУ Перевалка.
     */
    @NotNull(message = "Идентификатор расходной накладной не указан")
    UUID expenseInvoiceId;

    /**
     * Буквенный код типа перемещения (из РнО).
     */
    @NotBlank(message = "Буквенный код типа перемещения (из РнО) не указан")
    String cargoMovementTypeKey;

    /**
     * КССС-код подразделения (терминала) из справочника КССС "Контрагенты".
     */
    @NotBlank(message = "КССС код подразделения не указан")
    String subdivisionCode;

    /**
     * КССС-код типа транспорта на отгрузке (в РН) из справочника КССС "Типы транспорта".
     */
    @NotBlank(message = "КССС код типа транспорта (на отгрузке из терминала) не указан")
    String transportTypeCode;

    /**
     * КССС-код экспортера из справочника КССС "Контрагенты".
     */
    @NotBlank(message = "КССС код экспортера не указан")
    String exporterCode;

    /**
     * КССС-код (<b>не</b> r/3-код) порта назначения из справочника КССС "Транспортные узлы".
     */
    String destinationPortCode;

    /**
     * Номер ИМО танкера.
     */
    String tankerImo;

    /**
     * Признак удаления.
     */
    @NotNull(message = "Признак удаления не заполнен")
    Boolean deleted;

    /**
     * Список позиций.
     */
    @Valid
    @Size(min = 1, message = "Позиции акта отгрузки (расходной накладной) не указаны")
    List<Position> positions = new ArrayList<>();

    @Value
    @FieldNameConstants
    @JsonIgnoreProperties(value = "loadingAct", ignoreUnknown = true)
    public static class Position {
        /**
         * Номер коносамента.
         */
        @NotBlank(message = "Номер коносамента не указан")
        String ladingBillNumber;

        /**
         * Дата коносамента.
         */
        @NotNull(message = "Дата коносамента не указана")
        LocalDate ladingBillDate;

        /**
         * Номер паспорта качества.
         */
        String qualityPassportNumber;

        /**
         * Дата паспорта качества.
         */
        LocalDate qualityPassportDate;

        /**
         * Общая масса, отгруженная по коносаменту, т.
         */
        BigDecimal ladingBillTotalMass;

        /**
         * Номер поручения на отгрузку.
         */
        String loadingInstructionNumber;

        /**
         * Дата поручения на отгрузку.
         */
        LocalDate loadingInstructionDate;

        /**
         * Дата штампа "Погрузка разрешена".
         */
        LocalDate loadingAllowedStampDate;

        /**
         * Номер таможенной декларации (ТД).
         */
        String customDeclarationNumber;

        /**
         * КССС-код продукта из справочника КССС "Материально-технические ресурсы".
         */
        @NotBlank(message = "КССС код продукта не указан")
        String productCode;

        /**
         * Качественные характеристики.
         */
        @Valid
        QualityIndicators qualityIndicators;

        /**
         * Список списаний в позицию.
         */
        @Valid
        List<PositionExpense> expenses = new ArrayList<>();

        @NonFinal
        @Setter
        @JsonIgnore
        @EqualsAndHashCode.Exclude
        @ToString.Exclude
        LoadingActDto loadingAct;
    }

    @Value
    @FieldNameConstants
    public static class PositionExpense implements AcceptanceData<ExpenseAcceptance> {
        /**
         * Масса по ДО, т.
         */
        @NotNull(message = "Масса по ДО не указана")
        BigDecimal mass;

        /**
         * Объем операции, баррель.
         */
        BigDecimal volumeOperation;

        /**
         * Буквенный код типа перемещения (из ДО).
         */
        @NotBlank(message = "Буквенный код типа перемещения (из ДО) не указан")
        String cargoMovementTypeKey;

        /**
         * Приемы.
         */
        @Valid
        @Size(min = 1)
        List<ExpenseAcceptance> acceptances = new ArrayList<>();
    }

    @Value
    @FieldNameConstants
    public static class ExpenseAcceptance implements AcceptanceData.PositionData {
        /**
         * Дата документа приема (акта приема, инвентаризации, смешения, производства и т.д.).
         */
        @NotNull(message = "Дата документа приема не указана")
        LocalDate acceptanceDocumentDate;

        /**
         * Номер ТС приема (номер вагона или наименование танкера).
         */
        String acceptanceTransportNumber;

        /**
         * Номер ИМО танкера.
         */
        String acceptanceTankerImo;

        /**
         * Масса, списанная из ТС, т.
         */
        @NotNull(message = "Масса, списанная из ТС, не указана")
        BigDecimal shippedMass;
    }
}
