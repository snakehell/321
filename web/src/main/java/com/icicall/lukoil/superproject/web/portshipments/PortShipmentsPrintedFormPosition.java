package com.icicall.lukoil.superproject.web.portshipments;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionShipmentStatus;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Value
@Builder
public class PortShipmentsPrintedFormPosition {

    /**
     * Порядковый номер номинации в рамках порта.
     */
    int number;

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
     * Примечания.
     */
    String notes;

    /**
     * Уникальные даты поставки актов.
     */
    String shipDates;

    /**
     * Танкер.
     */
    String tankerName;

    /**
     * Плановый объем.
     */
    BigDecimal plannedVolume;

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

    /**
     * Список сгруппированных актов.
     */
    List<ActSummary> actSummaries;

    @Value
    @Builder
    public static class ActSummary {
        Date date;
        BigDecimal netVolume;
        BigDecimal grossVolume;
        BigDecimal barrelVolume;
    }

    /**
     * Возвращает кол-во строк для объединения ячеек по высоте для одной номинации.
     */
    @SuppressWarnings("unused")
    public int getMergedRowsQuantityByHeight() {
        return actSummaries.size();
    }

    @SuppressWarnings("unused")
    public String getDateInterval() {
        if (shippingDateSince != null && shippingDateTill != null) {
            return DateUtils.getDateInterval(shippingDateSince, shippingDateTill);
        }
        return null;
    }
}
