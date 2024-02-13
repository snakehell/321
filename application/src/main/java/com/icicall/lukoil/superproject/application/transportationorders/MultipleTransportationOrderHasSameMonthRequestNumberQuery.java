package com.icicall.lukoil.superproject.application.transportationorders;

import lombok.NonNull;

public interface MultipleTransportationOrderHasSameMonthRequestNumberQuery {
    /**
     * Метод позволяет проверить соответствие номера месячных заявок в плановых партиях
     * на основе которых формировали первый множественный заказ.
     * @param outgoingNumber Номер исходящего письма (одинаковый для всех заказов в рамках множественного)
     * @param orderNumber Номер транспортного заказа
     * @return true, если у всех плановых партий одинаковый номер месячной заявки,
     *         иначе если хотя бы у одной плановой партии он отличается - false
     */
    boolean perform(@NonNull Integer outgoingNumber, @NonNull String orderNumber);
}
