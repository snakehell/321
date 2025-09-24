package com.icicall.lukoil.superproject.integration.transshipmentacts.out;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.Collection;

/**
 * Акты слива, отгрузки и перевалки.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransshipmentActDto {
    /**
     * Уникальный идентификатор документа.
     */
    String id;

    /**
     * Номер документа текущей операции.
     */
    String number;

    /**
     * Дата документа текущей операции.
     */
    LocalDate date;

    /**
     * Дата поставки текущей операции.
     */
    LocalDate deliveryDate;

    /**
     * Тип операции.
     * RECEIPT (прием, код в WS S4HANA - 1)
     * DISPATCH (отгрузка, код в WS S4HANA - 2)
     */
    Operation operation;

    /**
     * Место перевалки (код транспортного узла справочника КССС «Транспортные узлы»).
     */
    String transshipmentPointCode;

    /**
     * Место назначения (код транспортного узла справочника КССС «Транспортные узлы»).
     */
    String destinationPointCode;

    /**
     * Тип транспорта (код способа транспортировки справочника КССС «Способы транспортировки»).
     */
    String transportationTypeCode;

    /**
     * Признак, является ли тип груза нефтепродуктом (поле необходимо для фильтрации в ИСУ УЦП).
     */
    boolean isOilProduct;

    /**
     * Признак акта стороннего терминала (поле необходимо для фильтрации в ИСУ УЦП).
     */
    boolean isRemoteTerminal;

    /**
     * Позиции акта.
     */
    Collection<TransshipmentActPositionDto> positions;

    /**
     * Дополнительные ЕИ.
     */
    Collection<VolumeWeightRecalculationParamDto> volumeWeightRecalculationParams;

    /**
     * Статус передачи документа в S4HANA.
     */
    String docStatus;

    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @Getter
    public enum Operation {
        RECEIPT("1"),
        DISPATCH("2");

        String code;
    }
}
