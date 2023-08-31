package com.icicall.lukoil.superproject.common.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DateUtils {
    public static DateTimeFormatter getDateFormatter() {
        return DateTimeFormatter.ofPattern("dd.MM.yyyy");
    }

    public static DateTimeFormatter getDateFormatterWithoutDots() {
        return DateTimeFormatter.ofPattern("ddMMyyyy");
    }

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
