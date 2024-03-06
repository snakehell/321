package com.icicall.lukoil.superproject.common.web.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

/**
 * Статусы сравнения.
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum CompareStatus {

    /**
     * Значения равны.
     */
    EQUAL("green-text"),

    /**
     * Значения отличаются.
     */
    UNEQUAL("red-text");

    @Getter
    String styleClass;
}
