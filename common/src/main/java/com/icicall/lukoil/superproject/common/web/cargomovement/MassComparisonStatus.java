package com.icicall.lukoil.superproject.common.web.cargomovement;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum MassComparisonStatus {
    NOT_COMPARED(2, ""),
    MATCHES(1, "fa fa-check confirmed"),
    MISMATCHES(0, "fa fa-times rejected");

    int priority;
    String iconStyle;
}
