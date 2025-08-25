package com.icicall.lukoil.superproject.common.plannedorders;

import java.time.LocalDate;

public interface PlannedOrderContent {
    String getPlannedOrderNumber();

    LocalDate getPlannedOrderDate();

    Integer getPlannedOrderChangeNumber();

    default boolean isFirstVersion() {
        return getPlannedOrderChangeNumber() == 0;
    }
}
