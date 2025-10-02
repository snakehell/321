package com.icicall.lukoil.superproject.common.plannedorders;

import com.icicall.lukoil.superproject.common.DocumentInfo;

import java.time.LocalDate;

public interface PlannedOrderContent extends DocumentInfo {
    String getPlannedOrderNumber();

    LocalDate getPlannedOrderDate();

    Integer getPlannedOrderChangeNumber();

    default boolean isFirstVersion() {
        return getPlannedOrderChangeNumber() == 0;
    }

    default String getNumber() {
        return getPlannedOrderNumber();
    }

    default LocalDate getDate() {
        return getPlannedOrderDate();
    }
}
