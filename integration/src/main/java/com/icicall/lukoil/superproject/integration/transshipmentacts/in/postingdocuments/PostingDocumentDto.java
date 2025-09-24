package com.icicall.lukoil.superproject.integration.transshipmentacts.in.postingdocuments;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.AcceptanceData;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.QualityIndicators;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.QualityPassport;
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
public class PostingDocumentDto implements AcceptanceData<PostingDocumentDto.Acceptance> {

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
    @JsonIgnoreProperties(value = "postingDocument", ignoreUnknown = true)
    public static class Acceptance implements AcceptanceData.PositionData {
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
