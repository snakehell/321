package com.icicall.lukoil.superproject.common.utils;

import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Date;
import java.util.Locale;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.DATE_TIME_PATTERN;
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

    public static DateTimeFormatter getDateTimeFormatter() {
        return DateTimeFormatter.ofPattern(DATE_TIME_PATTERN.getPattern())
                .withZone(ZoneId.systemDefault());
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

    public static String getDateInterval(LocalDate sinceDate, LocalDate tillDate) {
        return getDateInterval(sinceDate, tillDate, true);
    }

    public static String getDateInterval(LocalDate sinceDate, LocalDate tillDate, boolean withYear) {
        if (sinceDate == null || tillDate == null) {
            return "-";
        }

        boolean sameMonth = sinceDate.getMonthValue() == tillDate.getMonthValue();
        boolean sameYear = sinceDate.getYear() == tillDate.getYear();

        if (withYear) {

            if (sameMonth && sameYear) {
                return getDateFormatter(DateUtils.DatePattern.DD).format(sinceDate) + "-"
                        + getDateFormatter().format(tillDate);
            } else if (sameYear) {
                return getDateFormatter(DateUtils.DatePattern.DAY_MONTH).format(sinceDate) + "-"
                        + getDateFormatter().format(tillDate);
            }
            return getDateFormatter().format(sinceDate) + "-" + getDateFormatter().format(tillDate);

        } else {

            if (sameMonth) {
                return getDateFormatter(DateUtils.DatePattern.DD).format(sinceDate) + "-"
                        + getDateFormatter(DateUtils.DatePattern.DAY_MONTH).format(tillDate);
            }
            return getDateFormatter(DateUtils.DatePattern.DAY_MONTH).format(sinceDate) + "-"
                    + getDateFormatter(DateUtils.DatePattern.DAY_MONTH).format(tillDate);
        }
    }

    public static Date convertToDate(LocalDate date) {
        if (date == null) {
            return null;
        }

        return Date.from(date.atStartOfDay()
                .atZone(ZoneId.systemDefault())
                .toInstant());
    }

    public static String convertToPrepositionalCase(YearMonth yearMonth) {
        if (yearMonth == null) {
            return null;
        }

        ResourceBundle monthsBundle = ResourceBundle.getBundle("com.icicall.lukoil.superproject.common.Months");
        String prepositionalCaseMonth = monthsBundle.getString(yearMonth.getMonth().name() + "_prepositional");
        return prepositionalCaseMonth + " " + yearMonth.getYear();
    }

    public static String convertToNominativeCase(YearMonth yearMonth) {
        return convertToNominativeCase(yearMonth, " ");
    }

    public static String convertToNominativeCase(YearMonth yearMonth, String joiner) {
        if (yearMonth == null) {
            return null;
        }

        String formattedMonth = convertMonthToVerbal(yearMonth.getMonth());
        String formattedYear = String.valueOf(yearMonth.getYear());

        return String.format("%s%s%s", formattedMonth, joiner, formattedYear);
    }

    public static String convertMonthToVerbal(Month month) {
        if (month == null) {
            return null;
        }

        return month.getDisplayName(TextStyle.FULL_STANDALONE, new Locale("ru"));
    }

    /**
     * Преобразует строковое представление даты в объект LocalDate.
     * Ожидаемый формат входной строки: "yyyy-MM-dd".
     */
    public static LocalDate parse(String date) {
        if (StringUtils.isBlank(date)) {
            return null;
        }
        return LocalDate.parse(date);
    }

    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @Getter
    public enum DatePattern {
        DEFAULT("dd.MM.yyyy"),
        DATE_TIME_PATTERN("dd.MM.yyyy HH:mm"),
        DATE_TIME_PATTERN_FILE_NAME("dd-MM-yyyy_HH-mm-ss"),
        DEFAULT_WITHOUT_DOTS("ddMMyyyy"),
        DEFAULT_WITHOUT_DOTS_REVERSED("yyyyMMdd"),
        DEFAULT_WITH_DASHES("dd-MM-yyyy"),
        DEFAULT_WITH_TIME_AND_ZONE("dd.MM.yyyy HH:mm:ss z"),
        MM("MM"),
        MONTH_WORD("MMMM"),
        DD("dd"),
        YY("yy"),
        DAY_MONTH("dd.MM"),
        DAY_MONTH_WORD_YEAR("dd MMMM yyyy"),
        MONTH_YEAR("MM-yyyy"),
        MONTH_YEAR_FULL("LLLL yyyy"),
        MONTH_YEAR_FULL_WITH_UNDERSCORE("LLLL_yyyy"),
        MONTH_YEAR_WITH_DOT("MM.yyyy");

        String pattern;
    }
}
