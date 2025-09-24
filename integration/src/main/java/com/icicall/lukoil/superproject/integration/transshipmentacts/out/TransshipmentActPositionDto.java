package com.icicall.lukoil.superproject.integration.transshipmentacts.out;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;

/**
 * Позиции актов слива, отгрузки и перевалки.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransshipmentActPositionDto {
    /**
     * Уникальный идентификатор позиции документа.
     */
    String id;

    /**
     * Номер квитанции.
     * OIJ_EL_TKT_KEY/OIJ_EL_TKT_POSNR/OIJ_EL_TKT_VERSION/OIJ_EL_TKT_PURPOSE
     */
    String ticket;

    /**
     * Системный номер сбытового заказа (заявка).
     */
    String order;

    /**
     * Системный номер позиции сбытового заказа (заявка).
     */
    Integer orderPosition;

    /**
     * Номер материала (код продукта справочника КССС «Продукты»).
     */
    String materialCode;

    /**
     * Плановая партия из СУПер-Т.
     */
    String planBatchNumber;

    /**
     * Признак удаления.
     * Передача в WS S4HANA:
     * X - удалено
     * пусто - не удалено
     */
    Boolean deleted;

    /**
     * Идентификатор танкера (код танкера справочника СУПер «Танкеры»).
     */
    String vehicleCode;

    /**
     * Идентификатор названия танкера.
     */
    String vehicleNameId;

    /**
     * Номер/наименование транспортного средства.
     */
    String vehicleNumber;

    /**
     * Идентификатор транспортного средства IMO.
     */
    String vehicleImo;

    /**
     * Индикатор переадресации.
     */
    Boolean routeChangeIndicator;

    /**
     * Масса нетто.
     */
    BigDecimal quantityNet;

    /**
     * Единица измерения массы (код единицы измерения справочника КССС «Единицы измерения»).
     */
    String uomCode;

    /**
     * Номер МП.
     */
    String routeTelegramNumber;

    /**
     * Дата МП.
     */
    LocalDate routeTelegramDate;

    /**
     * Номер контейнера.
     */
    String containerNumber;

    /**
     * Номер грузовой таможенной декларации.
     */
    String customsCargoDeclaration;

    /**
     * Номер документа предыдущего плеча (отгрузка).
     */
    String actNumberPrevious;

    /**
     * Дата документа предыдущего плеча (отгрузка).
     */
    LocalDate actDatePrevious;

    /**
     * Идентификатор танкера предыдущего плеча (отгрузка, код танкера справочника СУПер «Танкеры»).
     */
    String vehicleCodePrevious;

    /**
     * Номер/наименование транспортного средства предыдущего плеча (отгрузка).
     */
    String vehicleNumberPrevious;

    /**
     * Идентификатор названия танкера предыдущего плеча.
     */
    String vehicleNameIdPrevious;

    /**
     * Номер партии излишка (по результатам передачи позиции акта инвентаризации).
     */
    String inventoryBatchPrev;

    /**
     * Дополнительные ЕИ.
     */
    Collection<AdditionalUomDto> additionalUoms;
}
