package com.icicall.lukoil.superproject.common.mailings.transshipmentacts;

import lombok.Value;

import java.util.List;

/**
 * Хранит данные акта приема с отклонениями.
 */
@Value
public class TransshipmentActDeviationDto {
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
     * Транспортный узел акта приема.
     */
    String transshipmentPointName;

    /**
     * Фактические данные.
     */
    List<TransshipmentActDeviationDetailDto> details;
}
