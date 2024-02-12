package com.icicall.lukoil.superproject.application.transportationorders;

import javax.validation.constraints.NotNull;

public interface MultipleTransportationOrderHasSameMonthRequestNumberQuery {
    /**
     * Метод позволяет проверить соответствие номера месячных заявок в плановых партиях
     * на основе которых формировали первый множественный заказ.
     * @param outgoingNumber Номер исходящего письма (одинаковый для всех заказов)
     * @return true, если у всех плановых партий одинаковый номер месячной заявки,
     *         иначе если хотя бы у одной плановой партии он отличается - false
     */
    boolean perform(@NotNull Integer outgoingNumber);
}
