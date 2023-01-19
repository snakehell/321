package com.icicall.lukoil.superproject.common.integration.transshipmentacts;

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
public class TransshipmentAct {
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
     * Позиции акта.
     */
    Collection<TransshipmentActPosition> positions;

    /**
     * Дополнительные ЕИ.
     */
    Collection<VolumeWeightRecalculationParam> volumeWeightRecalculationParams;

    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @Getter
    public enum Operation {
        RECEIPT("1"),
        DISPATCH("2");

        String code;
    }

    public static class Constants {
        public static String JOB_TYPE = "transshipmentActs";
    }
}
