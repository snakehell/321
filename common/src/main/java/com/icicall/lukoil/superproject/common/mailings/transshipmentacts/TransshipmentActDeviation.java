package com.icicall.lukoil.superproject.common.mailings.transshipmentacts;

import lombok.Value;

import java.util.List;

/**
 * Хранит данные акта приема с отклонениями.
 */
@Value
public class TransshipmentActDeviation {
    /**
     * Тип отклонения.
     */
    TransshipmentActDeviationType deviationType;

    /**
     * Номер акта приема.
     */
    String actNumber;

    /**
     * Дата акта приема.
     */
    String actDate;

    /**
     * Фактические данные.
     */
    List<TransshipmentActDeviationDetail> deviationDetails;
}
