package com.icicall.lukoil.superproject.integration.postingdocuments;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Setter;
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
public class PostingDocumentDto {

    /**
     * КССС код подразделения из справочника КССС Контрагенты.
     */
    @NotBlank(message = "КССС код подразделения не указан")
    String subdivisionCode;

    /**
     * ID документа оприходования (ДО) в ИСУ Перевалка.
     */
    @NotNull(message = "ID документа оприходования (ДО) не указан")
    UUID postingDocumentId;

    /**
     * Номер ДО в ИСУ Перевалка.
     */
    @NotBlank(message = "Номер ДО не указан")
    String postingDocumentNumber;

    /**
     * Буквенный код типа перемещения.
     */
    @NotBlank(message = "Буквенный код типа перемещения не указан")
    String cargoMovementTypeKey;

    /**
     * КССС код типа транспорта (на отгрузке из терминала) из справочника КССС Типы транспорта.
     */
    @NotBlank(message = "КССС код типа транспорта (на отгрузке из терминала) не указан")
    String transportTypeCode;

    /**
     * КССС код Экспортера из справочника КССС Контрагенты.
     */
    String exporterKsssCode;

    /**
     * КССС код продукта из справочника КССС ТМЦ и услуги.
     */
    @NotBlank(message = "КССС код продукта не указан")
    String mtrKsssCode;

    /**
     * Паспорта качества.
     */
    @Valid
    List<QualityPassport> qualityPassports = new ArrayList<>();

    /**
     * Масса в тоннах из ДО.
     */
    @NotNull(message = "Масса ДО не указана")
    BigDecimal mass;

    /**
     * Объем в баррелях из ДО.
     */
    BigDecimal volume;

    /**
     * Признак удаления.
     */
    @NotNull(message = "Признак удаления не заполнен")
    Boolean deleted;

    /**
     * Качественные характеристики.
     */
    @Valid
    QualityIndicators qualityIndicators;

    /**
     * Приемы для списания.
     */
    @Valid
    @Size(min = 1, message = "Приемы для списания не указаны")
    List<Acceptance> acceptances = new ArrayList<>();

    @Value
    @FieldNameConstants
    public static class QualityPassport {
        /**
         * Номер паспорта качества.
         */
        @NotBlank(message = "Номер паспорта качества не указан")
        String qualityPassportNumber;

        /**
         * Дата паспорта качества.
         */
        @NotNull(message = "Дата паспорта качества не указана")
        LocalDate qualityPassportDate;
    }

    @Value
    @FieldNameConstants
    public static class QualityIndicators {
        /**
         * Плотность при 20 °C.
         */
        BigDecimal density20;

        /**
         * Содержание воды (массовая доля), %.
         */
        BigDecimal massFractionWater;

        /**
         * Содержание серы (массовая доля), %.
         */
        BigDecimal massFractionSulfur;

        /**
         * Содержание механических примесей (массовая доля), %.
         */
        BigDecimal massFractionSediments;

        /**
         * Содержание хлорсод. солей (массовая доля), %.
         */
        BigDecimal massFractionChlorineSalts;

        /**
         * Содержание хлорсод. солей (массовая концентрация), мг/дм³.
         */
        BigDecimal massFractionChlorineSaltsMg;
    }

    @Value
    @FieldNameConstants
    @JsonIgnoreProperties(value = "postingDocument", ignoreUnknown = true)
    public static class Acceptance {
        /**
         * Номер документа приема (акта приема, инвентаризации, смешения, производства и т.д.).
         */
        @NotBlank(message = "Номер документа приема не указан")
        String acceptanceDocumentNumber;

        /**
         * Дата документа приема (акта приема, инвентаризации, смешения, производства и т.д.).
         */
        @NotNull(message = "Дата документа приема не указана")
        LocalDate acceptanceDocumentDate;

        /**
         * Масса оприходованная ТС в акте приема, инвентаризации, смешения, производства и т.д., т.
         */
        @NotNull(message = "Масса оприходованная ТС не указана")
        BigDecimal acceptanceMass;

        /**
         * Номер приходной накладной.
         */
        String incomingInvoiceNumber;

        /**
         * Дата приходной накладной.
         */
        LocalDate incomingInvoiceDate;

        /**
         * КССС код станции назначения.
         */
        String destinationStationCode;

        /**
         * Номер транспортного средства (вагон, танкер).
         */
        String acceptanceTransportNumber;

        /**
         * Номер ИМО танкера.
         */
        String acceptanceTankerImo;

        @NonFinal
        @Setter
        @JsonIgnore
        PostingDocumentDto postingDocument;
    }
}
