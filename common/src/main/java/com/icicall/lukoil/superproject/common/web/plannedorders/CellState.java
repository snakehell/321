package com.icicall.lukoil.superproject.common.web.plannedorders;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum CellState {
    AVAILABLE(""),
    CLOSED_FOR_EDITING(""),
    UNAVAILABLE("outdated");

    String colour;
}
