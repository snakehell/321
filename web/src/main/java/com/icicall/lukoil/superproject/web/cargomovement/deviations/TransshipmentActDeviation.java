package com.icicall.lukoil.superproject.web.cargomovement.deviations;

import lombok.Value;

import java.util.List;

/**
 * Класс отражает данные отклонений акта, используется для отображения данных в рассылке Отклонений.
 */
@Value
public class TransshipmentActDeviation {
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
     * Фактические данные по отклонениям.
     */
    List<TransshipmentActDeviationDetail> details;
}
