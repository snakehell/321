package com.icicall.lukoil.superproject.common.utils;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.DEFAULT;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DateUtils {
    public static DateTimeFormatter getDateFormatter() {
        return DateTimeFormatter.ofPattern(DEFAULT.getPattern());
    }

    public static DateTimeFormatter getDateFormatter(DatePattern datePattern) {
        return getDateFormatter(datePattern, new Locale("ru"));
    }

    public static DateTimeFormatter getDateFormatter(DatePattern datePattern, Locale locale) {
        return DateTimeFormatter.ofPattern(datePattern.getPattern(), locale);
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

    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @Getter
    public enum DatePattern {
        DEFAULT("dd.MM.yyyy"),
        DEFAULT_WITHOUT_DOTS("ddMMyyyy"),
        MM("MM"),
        MONTH_WORD("MMMM"),
        DD("dd"),
        YY("yy");

        String pattern;
    }
}
