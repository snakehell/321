package com.icicall.lukoil.superproject.common.mailings.transshipmentacts;

import lombok.Value;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Value
@FieldNameConstants
public class TransshipmentActDeviationDeviationData {
    /**
     * Номер вагона.
     */
    String wagonNumber;

    /**
     * Номер документа отгрузки.
     */
    String waybillNumber;

    /**
     * Номер контракта между Заказчиком и грузополучателем.
     */
    String contractNumber;

    /**
     * Значение отклонения.
     */
    BigDecimal deviationVolume;

    /**
     * Тип отклонения.
     */
    TransshipmentActDeviationType deviationType;
}
