package com.icicall.lukoil.superproject.common.transshipmentactpositions;

import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.supplychains.SupplyChainReportDto;
import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.UUID;

/**
 * Используется при формировании позиций в попапе для создания актов (CreateTransshipmentActPopup).
 */
@Value
@Builder
public class TransshipmentActPositionBuildingParameters {
    /**
     * Идентификаторы выбранных записей.
     */
    List<UUID> ids;

    /**
     * Тип формируемого акта.
     */
    TransshipmentActTypeDto actType;

    /**
     * Условие отгрузки формируемого акта.
     */
    ShipmentConditionDto shipmentCondition;

    /**
     * Признак формирования акта отгрузки на основании отгрузки с НПЗ.
     */
    boolean technicalTransshipmentShift;

    /**
     * Текущий режим отчета.
     */
    ReportDataType currentReportDataType;

    /**
     * Группы позиций с распределенным по FIFO объемом.
     */
    List<FifoDistributionGroup> fifoGroups;

    /**
     * Номера ТС отгрузки из фильтра в РМ.
     */
    List<String> shipmentVehicleNumbers;

    /**
     * Выбранные записи (используются при формировании позиций в CreateActsPopup).
     */
    List<SupplyChainReportDto> items;
}
