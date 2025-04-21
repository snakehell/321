package com.icicall.lukoil.superproject.web.cargomovement.deviations;

import lombok.Value;

/**
 * Класс отражает фактические данные отклонения, используется для отображения данных в рассылке Отклонений.
 */
@Value
public class TransshipmentActDeviationDetail {
    /**
     * Данные по вагону.
     */
    String shipmentInfo;

    /**
     * Значение отклонения.
     * <br>
     * Для отклонений при сливе более 5% отображается процент отклонения<br>
     * Для зеркальных отклонений отображается объем позиций акта приема.
     */
    String deviationInfo;
}
