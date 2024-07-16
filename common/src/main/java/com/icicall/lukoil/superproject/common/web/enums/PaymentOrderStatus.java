package com.icicall.lukoil.superproject.common.web.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum PaymentOrderStatus {
    /**
     * Оплачено.
     */
    PAID("green-text"),

    /**
     * Сторнировано.
     */
    REJECTED("red-text");

    @Getter
    String styleClass;
}
