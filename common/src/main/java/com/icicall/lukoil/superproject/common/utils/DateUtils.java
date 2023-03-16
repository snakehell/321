package com.icicall.lukoil.superproject.common.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.time.LocalDate;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DateUtils {

    public static LocalDate getStartOfMonth(@NonNull LocalDate date) {
        return date.withDayOfMonth(1);
    }

    public static LocalDate getEndOfMonth(@NonNull LocalDate date) {
        return LocalDate.of(date.getYear(), date.getMonth(), date.lengthOfMonth());
    }

    public static LocalDate getStartOfCurrentMonth() {
        return getStartOfMonth(LocalDate.now());
    }

    public static LocalDate getEndOfCurrentMonth() {
        return getEndOfMonth(LocalDate.now());
    }
}
