package com.icicall.lukoil.superproject.integration.tariffsections;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Тарифный участок (СУПер).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TariffSectionDto {
    /**
     * Код тарифного участка (Транснефть).
     */
    String code;

    /**
     * Название тарифного участка.
     */
    String name;

    /**
     * Признак удаления (X - удалено, пусто - не удалено).
     */
    Boolean deleted;
}
