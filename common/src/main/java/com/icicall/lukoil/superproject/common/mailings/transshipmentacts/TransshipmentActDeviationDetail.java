package com.icicall.lukoil.superproject.common.mailings.transshipmentacts;

import lombok.Value;

/**
 * Хранит фактические данные отклонений в виде вагона и значения отклонения.
 */
@Value
public class TransshipmentActDeviationDetail {
    /**
     * Номер вагона.
     * <br>
     * Для отклонений при сливе более 5% отображается номер одного вагона<br>
     * Для зеркальных отклонений отображаются номера нескольких вагонов.
     */
    String wagonInfo;

    /**
     * Значение отклонения.
     * <br>
     * Для отклонений при сливе более 5% отображается процент отклонения<br>
     * Для зеркальных отклонений отображается объем позиций акта приема.
     */
    String deviationInfo;
}
