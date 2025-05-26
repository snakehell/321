package com.icicall.lukoil.superproject.integration.inventoryacts;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Collection;

/**
 * Позиции актов слива, отгрузки и перевалки (СУПер).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryActPositionDto {
    /**
     * Уникальный идентификатор позиции документа.
     */
    String id;

    /**
     * Номер материала (код продукта справочника КССС «Продукты»).
     */
    String materialCode;

    /**
     * Масса нетто.
     */
    BigDecimal quantityNet;

    /**
     * Масса брутто.
     */
    BigDecimal quantityGross;

    /**
     * Единица измерения массы (код единицы измерения справочника КССС «Единицы измерения»).
     */
    String uomCode;

    /**
     * Завод (код завода справочника КССС «Заводы»).
     */
    String refineryCode;

    /**
     * Системный номер контракта (код контракта справочника ИСУ Лукойл «Контракты»).
     */
    String contractCode;

    /**
     * Владелец ресурса (код контрагента справочника КССС «Контрагенты»).
     */
    String resourceOwnerCode;

    /**
     * Признак недостачи.
     * Передача в WS S4HANA:
     * X - недостача
     * пусто - излишек
     */
    Boolean loss;

    /**
     * Признак удаления.
     * Передача в WS S4HANA:
     * X - удалено
     * пусто - не удалено
     */
    Boolean deleted;

    /**
     * Списания недостач.
     */
    Collection<ShortageAllocationDto> shortageAllocations;
}
