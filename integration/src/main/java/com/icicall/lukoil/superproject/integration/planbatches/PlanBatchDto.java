package com.icicall.lukoil.superproject.integration.planbatches;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;

/**
 * Плановые партии (СУПер).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlanBatchDto {

    /**
     * Уникальный номер плановой партии.
     */
    String number;

    /**
     * Внешний номер хоз. операции.
     */
    String businessOperation;

    /**
     * Внутренний номер номинации.
     */
    String nomination;

    /**
     * Компания, планирующая отгрузку (код справочника КССС «Контрагенты»).
     */
    String planningCompanyCode;

    /**
     * Материал (код справочника КССС «Продукты»).
     */
    String productCode;

    /**
     * Количество.
     */
    BigDecimal quantityNet;

    /**
     * Единица измерения массы (код справочника КССС «Единицы измерения»).
     */
    String uomCode;

    /**
     * Код договора продажи.
     */
    String salesContractCode;

    /**
     * Позиция договора продажи.
     */
    Integer salesContractPosition;

    /**
     * Код заказа.
     */
    String salesOrderCode;

    /**
     * Позиция заказа.
     */
    Integer salesOrderPosition;

    /**
     * Код договора закупки.
     */
    String purchaseContractCode;

    /**
     * Позиция договора закупки.
     */
    Integer purchaseContractPosition;

    /**
     * Условие поставки (код справочника КССС «Условия поставки»).
     */
    String supplyConditionCode;

    /**
     * Направление поставки (код справочника КССС «Направления поставки»).
     */
    String supplyDirectionCode;

    /**
     * Место отправления (код транспортного узла справочника КССС «Транспортные узлы»).
     */
    String departurePointCode;

    /**
     * Место назначения (код транспортного узла справочника КССС «Транспортные узлы»).
     */
    String destinationPointCode;

    /**
     * Дата отгрузки.
     */
    LocalDate shippingDate;

    /**
     * Условие отгрузки (код справочника КССС «Условия отгрузки»).
     */
    String shipmentConditionCode;

    /**
     * Признак компаундирования.
     */
    Boolean compounded;

    /**
     * Маршрут.
     */
    String route;

    /**
     * Признак удаления (X - удалено, пусто - не удалено).
     */
    Boolean deleted;

    /**
     * Код типа нефти.
     */
    String oilTypeCode;

    /**
     * Район сбыта (код справочника КССС «Районы сбыта»).
     */
    String salesPlaceCode;

    /**
     * Массив лицензионных участков.
     */
    Collection<Integer> tractCodes;

    /**
     * Таблица партнеров.
     */
    Collection<PartnerDto> partners;
}
