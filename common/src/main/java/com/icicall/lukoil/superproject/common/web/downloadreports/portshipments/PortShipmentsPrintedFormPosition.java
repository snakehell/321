package com.icicall.lukoil.superproject.common.web.downloadreports.portshipments;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionShipmentStatus;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

@Value
@Builder
public class PortShipmentsPrintedFormPosition {

    /**
     * Позиция.
     */
    String position;

    /**
     * Дата погрузки с.
     */
    LocalDate shippingDateSince;

    /**
     * Дата погрузки по.
     */
    LocalDate shippingDateTill;

    /**
     * Дата погрузки.
     */
    Date loadingDate;

    /**
     * Танкер.
     */
    String tankerName;

    /**
     * Плановый объем.
     */
    BigDecimal plannedVolume;

    /**
     * Факт (брутто).
     */
    BigDecimal actualGrossVolume;

    /**
     * Факт (нетто).
     */
    BigDecimal actualNetVolume;

    /**
     * Факт (баррели).
     */
    BigDecimal actualBarrelVolume;

    /**
     * Пункт разгрузки.
     */
    String unloadPoint;

    /**
     * Флаг наличия погрузочных инструкций.
     */
    boolean hasLoadingInstructions;

    /**
     * Статус позиций танкерной номинации.
     */
    TankerloadPositionShipmentStatus status;

    /**
     * Груз партий, связанных с номинацией.
     */
    String grade;

    /**
     * Покупатель.
     */
    String buyer;

    /**
     * Дата коносамента.
     */
    Date billOfLadingDate;

    /**
     * Флаг (поле флаг танкера из Танкерных номинаций).
     */
    String tankerFlag;

    /**
     * Полный юридический номер сбытового/агентского контракта привязанной плановой партии,
     * если все связанные плановые партии имеют один и тот же номер контракта.
     * Символ *, если связанные плановые партии имеют разные номера контрактов.
     */
    String contract;

    /**
     * Значения СP date погрузочных инструкций, связанных с танкерной номинацией.
     */
    String charterPartyDates;

    /**
     * Инспектор.
     */
    String surveyor;

    @SuppressWarnings("unused")
    public String getDateInterval() {
        if (shippingDateSince != null && shippingDateTill != null) {
            return DateUtils.getDateInterval(shippingDateSince, shippingDateTill);
        }
        return null;
    }
}
