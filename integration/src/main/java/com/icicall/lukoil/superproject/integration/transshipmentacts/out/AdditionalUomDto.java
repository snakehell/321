package com.icicall.lukoil.superproject.integration.transshipmentacts.out;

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
public class AdditionalUomDto {
    /**
     * Идентификатор дополнительной единицы измерения (код единицы измерения справочника КССС «Единицы измерения»).
     */
    String uomCode;

    /**
     * Количество.
     */
    BigDecimal quantity;
}
