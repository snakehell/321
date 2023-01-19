package com.icicall.lukoil.superproject.common.integration.transshipmentacts;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Дополнительные единицы измерения для позиций актов слива, отгрузки и перевалки.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdditionalUom {
    /**
     * Идентификатор дополнительной единицы измерения (код единицы измерения справочника КССС «Единицы измерения»).
     */
    String uomCode;

    /**
     * Количество.
     */
    BigDecimal quantity;
}
