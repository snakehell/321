package com.icicall.lukoil.superproject.integration.transshipmentacts.out;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Параметры объемно-массового пересчета для актов слива, отгрузки и перевалки.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VolumeWeightRecalculationParamDto {
    /**
     * Идентификатор параметра.
     */
    String code;

    /**
     * Значение параметра.
     */
    String value;

    /**
     * Единица измерения значения параметра (код единицы измерения справочника КССС «Единицы измерения»).
     */
    String uomCode;
}
